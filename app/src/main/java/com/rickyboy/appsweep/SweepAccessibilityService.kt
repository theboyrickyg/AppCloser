package com.rickyboy.appsweep

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.net.Uri
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Live state of a Close All sweep, watched by the main screen. */
object EasySweep {
    data class State(
        val running: Boolean = false,
        val percent: Int = 0,
        val current: String = "",
        val result: SweepResult? = null,
        /** What App Closer saw when it couldn't press a button (to send to the developer). */
        val report: String = ""
    )

    val state = MutableStateFlow(State())

    /** Each app as it's closed, so the list can drop it straight away. */
    val closedNow = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 64)

    /** Every app closed (or found already closed) in the last sweep, for the final list. */
    val closedPkgs: MutableSet<String> = java.util.Collections.synchronizedSet(HashSet())

    /** Apps whose Force stop couldn't be pressed in the last sweep. */
    val failedPkgs: MutableSet<String> = java.util.Collections.synchronizedSet(HashSet())
}

/**
 * App Closer's one setup step, switched on once in Settings → Accessibility.
 * Closes apps by opening each one's App info page and pressing Force stop (and Clear cache),
 * behind a full-screen progress card so the person doesn't see the screens flicking.
 */
class SweepAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: SweepAccessibilityService? = null
            private set

        fun isOn() = instance != null

        /** How often to look at the screen while waiting for a Settings button (was 70 ms). */
        private const val POLL_MS = 20L

        /** Called (on the main thread) when the service switches on, so the screen can update. */
        val readyListeners = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

        val SETTINGS_PACKAGES = setOf(
            "com.android.settings", "com.android.tv.settings", "com.google.android.tv.settings",
            "com.samsung.android.settings", "com.miui.securitycenter"
        )

        /** True if switched on in Settings, even if the service hasn't connected yet. */
        fun isEnabledInSettings(ctx: Context): Boolean {
            val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
            val me = ComponentName(ctx, SweepAccessibilityService::class.java)
            return enabled.split(':').any {
                ComponentName.unflattenFromString(it)?.let { c -> c == me } ?: false
            }
        }
    }

    enum class Finish { OPEN_APP, GO_HOME }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    private var busy = false
    private val report = StringBuilder()
    private var notes = 0

    private fun note(msg: String) {
        if (notes++ < 4) report.append(msg).append("\n\n")
    }

    /** Words visible on screen right now (for the report). */
    private fun screenTexts(): String {
        val out = ArrayList<String>()
        fun walk(n: AccessibilityNodeInfo?, depth: Int) {
            if (n == null || depth > 25 || out.size >= 45) return
            val t = n.text?.toString()?.trim().orEmpty()
            val id = n.viewIdResourceName?.substringAfter(":id/").orEmpty()
            if (t.isNotEmpty()) out.add(if (id.isNotEmpty()) "$t [$id]" else t)
            for (i in 0 until n.childCount) walk(try { n.getChild(i) } catch (_: Exception) { null }, depth + 1)
        }
        roots().forEach { walk(it, 0) }
        return out.joinToString(" | ")
    }
    private var overlay: View? = null
    /** "Closing" or "Clearing cache" on the cover screen. */
    private var verb = ""

    /**
     * The service's words in the language picked in App Closer. Android 13+ does this by itself;
     * older phones only switch activities, so the overlay asks for the chosen language here.
     */
    private fun tr(id: Int, vararg args: Any): String {
        val locales = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales()
        val ctx = if (android.os.Build.VERSION.SDK_INT < 33 && !locales.isEmpty) {
            val conf = android.content.res.Configuration(resources.configuration)
            conf.setLocale(locales[0])
            createConfigurationContext(conf)
        } else this
        return ctx.getString(id, *args)
    }
    private val isTv by lazy { packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) }
    private val tvRows = HashMap<String, View>()
    private var tvRemaining = 0

    // ---------- Service lifecycle ----------

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        readyListeners.forEach { try { it() } catch (_: Exception) { } }
        // Switched on from App Closer's setup steps: come straight back, like pressing Back
        val prefs = getSharedPreferences("appsweep", MODE_PRIVATE)
        if (prefs.getBoolean("setup_pending", false)) {
            prefs.edit().putBoolean("setup_pending", false).apply()
            try {
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .putExtra("setup_done", true)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
            } catch (_: Exception) {
            }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onInterrupt() {}

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Nothing to do between sweeps: App Closer only looks at the screen while it's closing apps
    }

    // ---------- The sweep ----------

    /**
     * Closes [apps] (package to label). [forceStop] / [clearCache] choose what's done to each.
     * Returns false if a sweep is already running.
     */
    fun sweep(
        apps: List<Pair<String, String>>,
        forceStop: Boolean = true,
        clearCache: Boolean = true,
        finish: Finish = Finish.OPEN_APP
    ): Boolean {
        if (busy) return false
        busy = true
        verb = tr(if (forceStop) R.string.verb_closing else R.string.verb_clearing)
        scope.launch {
            val sweeper = Sweeper(applicationContext)
            val ramBefore = sweeper.availableRam()
            val diskBefore = sweeper.freeStorage()
            var closed = 0
            report.setLength(0)
            notes = 0
            EasySweep.closedPkgs.clear()
            EasySweep.failedPkgs.clear()
            report.append("Phone: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, Android ${android.os.Build.VERSION.RELEASE}\n\n")
            publish(true, 2, "")
            withContext(Dispatchers.Main) { showOverlay(apps) }
            try {
                apps.forEachIndexed { i, (pkg, label) ->
                    if (forceStop && !isTv && sweeper.isStopped(pkg)) {
                        // already fully closed: skip its Settings page (saves a few seconds each)
                        EasySweep.closedPkgs.add(pkg)
                        EasySweep.closedNow.tryEmit(pkg)
                        withContext(Dispatchers.Main) { removeTvRow(pkg) }
                        return@forEachIndexed
                    }
                    publish(true, 3 + 92 * i / apps.size.coerceAtLeast(1), label)
                    updateOverlay(i + 1, apps.size, label)
                    val ok = processApp(pkg, label, forceStop, clearCache)
                    withContext(Dispatchers.Main) { removeTvRow(pkg) }
                    if (ok) {
                        closed++
                        if (forceStop) {
                            EasySweep.closedPkgs.add(pkg)
                            EasySweep.closedNow.tryEmit(pkg)
                        }
                    } else if (forceStop) {
                        EasySweep.failedPkgs.add(pkg)
                    }
                }
            } catch (_: Exception) {
            }
            publish(true, 98, "")
            withContext(Dispatchers.Main) { closeSettingsPage() }
            delay(600)   // let Android reclaim memory (the app re-reads "after" once things settle)
            val result = SweepResult(
                closed = closed,
                ramFreed = (sweeper.availableRam() - ramBefore).coerceAtLeast(0),
                cacheFreed = (sweeper.freeStorage() - diskBefore).coerceAtLeast(0)
            )
            EasySweep.state.value = EasySweep.State(
                running = false, percent = 100, current = "", result = result,
                report = if (notes > 0) report.toString() else ""
            )
            withContext(Dispatchers.Main) {
                when (finish) {
                    Finish.OPEN_APP -> startActivity(
                        Intent(this@SweepAccessibilityService, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    )
                    Finish.GO_HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
                }
                delay(400)
                hideOverlay()
            }
            busy = false
        }
        return true
    }

    /**
     * Pro: "Stop auto-starting". Opens the app's App info, then Battery, and picks Restricted
     * (or switches off Allow background usage / activity). Android lets the person do this
     * themselves; App Closer just presses the buttons. [done] gets true if it was set.
     */
    /** How Stop auto-starting went. BLOCKED: the phone greys the option out for this app. */
    enum class Restrict { DONE, FAILED, BLOCKED }

    fun restrictBackground(pkg: String, label: String, done: (Restrict, String) -> Unit): Boolean {
        if (busy) return false
        busy = true
        verb = tr(R.string.verb_stopping)
        scope.launch {
            var ok = Restrict.FAILED
            restrictLog.setLength(0)
            restrictLog.append("Phone: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, Android ${android.os.Build.VERSION.RELEASE}\n")
            withContext(Dispatchers.Main) { showOverlay(listOf(pkg to label)) }
            updateOverlay(1, 1, label)
            try {
                ok = restrictHere(pkg, label)
            } catch (e: Exception) {
                restrictLog.append("Error: ${e.javaClass.simpleName}\n")
            }
            withContext(Dispatchers.Main) { closeSettingsPage() }
            withContext(Dispatchers.Main) {
                startActivity(
                    Intent(this@SweepAccessibilityService, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
                delay(400)
                hideOverlay()
                busy = false
                done(ok, restrictLog.toString())
            }
        }
        return true
    }

    /** What Stop auto-starting saw, for the "Copy report" button when it can't finish. */
    private val restrictLog = StringBuilder()

    private fun rlog(step: String) {
        restrictLog.append(step).append("\nScreen showed: ").append(screenTexts()).append("\n\n")
    }

    /** A tappable row whose words include "battery" (Battery, App battery usage, Battery app usage…). */
    private fun findBatteryRow(): AccessibilityNodeInfo? =
        find(texts.battery) ?: walkFind(1) {
            val t = label(it)
            t.length in 4..40 && t.contains("battery", ignoreCase = true) && !t.contains("%")
        }.firstOrNull()

    /** On the battery page: "Restricted", or a switch row about background use. */
    private fun findRestrictChoice(): AccessibilityNodeInfo? =
        find(texts.restricted) ?: find(texts.allowBackground) ?: walkFind(1) {
            val t = label(it)
            t.length in 6..50 && t.contains("background", ignoreCase = true) &&
                (t.contains("allow", ignoreCase = true) || t.contains("usage", ignoreCase = true) || t.contains("activity", ignoreCase = true))
        }.firstOrNull()

    private suspend fun restrictHere(pkg: String, label: String): Restrict {
        withContext(Dispatchers.Main) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null))
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
            )
        }
        delay(250)
        if (waitFor(4000) { find(texts.forceStop) } == null) { rlog("App info didn't open"); return Restrict.FAILED }
        // the battery row is often further down the page: scroll a little at a time until it shows
        var battery = findBatteryRow()
        var tries = 0
        while (battery == null && tries < 6) {
            walkFind(1) { it.isScrollable }.firstOrNull()?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            delay(400)
            battery = findBatteryRow()
            tries++
        }
        if (battery == null) { rlog("No battery row on App info"); return Restrict.FAILED }
        restrictLog.append("Battery row: ${label(battery)}\n")
        if (!click(battery)) { rlog("Battery row wouldn't press"); return Restrict.FAILED }
        val choice = waitFor(3500) { findRestrictChoice() }
        if (choice == null) { rlog("No Restricted / background option on the battery page"); return Restrict.FAILED }
        restrictLog.append("Option: ${label(choice)}\n")
        // greyed out: this phone doesn't let anyone change it for this app (e.g. Digital Wellbeing)
        val sw = switchNear(choice)
        if (!isEnabled(choice) || (sw != null && !isEnabled(sw))) { rlog("Option is greyed out"); return Restrict.BLOCKED }
        if (texts.restricted.any { label(choice).equals(it, ignoreCase = true) }) {
            if (!click(choice)) { rlog("Restricted wouldn't press"); return Restrict.FAILED }
            // older Pixels ask "Restrict app?": press its button
            waitFor(900) { walkFind(1) { it.viewIdResourceName == "android:id/button1" }.firstOrNull() }?.let { click(it) }
            delay(150)
            return Restrict.DONE
        }
        // newer phones: an "Allow background usage / activity" switch. Only switch it off if it's on.
        val on = switchStateNear(choice)
        restrictLog.append("Switch was: ${on ?: "unknown"}\n")
        if (on == false) return Restrict.DONE
        // press the switch itself: on newer Pixels and Motos, tapping the words opens another page
        val pressed = sw?.let { click(it) } ?: click(choice)
        delay(300)
        val after = switchStateNear(choice)
        if (!pressed || after == true) { rlog("Background switch didn't turn off"); return Restrict.FAILED }
        return Restrict.DONE
    }

    /** The switch itself in the same row as [node]. */
    private fun switchNear(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var row: AccessibilityNodeInfo? = node
        repeat(3) {
            val p = row?.parent ?: return null
            row = p
            var found: AccessibilityNodeInfo? = null
            fun walk(n: AccessibilityNodeInfo?, d: Int) {
                if (n == null || d > 6 || found != null) return
                if (n.isCheckable) { found = n; return }
                for (i in 0 until n.childCount) walk(n.getChild(i), d + 1)
            }
            walk(p, 0)
            if (found != null) return found
        }
        return null
    }

    /** The on/off state of the switch in the same row as [node], or null if there isn't one. */
    private fun switchStateNear(node: AccessibilityNodeInfo): Boolean? {
        var row: AccessibilityNodeInfo? = node
        repeat(3) {
            val p = row?.parent ?: return@repeat
            row = p
            var found: Boolean? = null
            fun walk(n: AccessibilityNodeInfo?, d: Int) {
                if (n == null || d > 6 || found != null) return
                if (n.isCheckable) { found = n.isChecked; return }
                for (i in 0 until n.childCount) walk(n.getChild(i), d + 1)
            }
            walk(p, 0)
            if (found != null) return found
        }
        return null
    }

    private fun publish(running: Boolean, pct: Int, current: String) {
        EasySweep.state.value = EasySweep.State(running = running, percent = pct, current = current, result = null)
        overlayProgress()?.post { overlayProgress()?.progress = pct }
    }

    /**
     * Opens the app's App info page and presses the buttons.
     * Returns true if the app is closed afterwards (including if it was already closed).
     */
    private suspend fun processApp(pkg: String, label: String, forceStop: Boolean, clearCache: Boolean): Boolean {
        withContext(Dispatchers.Main) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null))
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
            )
        }
        delay(60)   // speed (Ricky, 17 Dec: twice as fast): start looking almost at once

        // Wait for this app's page (its name on screen) and the Force stop button
        val stopButton = waitFor(4000) {
            val node = find(texts.forceStop)
            if (node != null && (onScreen(label) || it > 900)) node else null
        }
        if (stopButton == null) {
            note("$label: couldn't find the Force stop button.\nScreen showed: ${screenTexts()}")
            return false
        }

        var closed = !isEnabled(stopButton)          // greyed out = already closed
        if (forceStop && !closed) {
            val stopBounds = android.graphics.Rect()
            stopButton.getBoundsInScreen(stopBounds)
            if (!click(stopButton)) {
                note("$label: Force stop button wouldn't press.")
            } else {
                val ok = waitFor(2500) { findConfirm(stopBounds) }
                if (ok == null) {
                    note("$label: no confirm box found after pressing Force stop.\nScreen showed: ${screenTexts()}")
                } else {
                    click(ok)
                }
                // Success if the confirm was pressed, or the Force stop button has now greyed out.
                // Speed: only wait for the grey-out when there was no confirm box (Ricky: 40 apps took 2 min)
                closed = ok != null ||
                    waitFor(700) { find(texts.forceStop)?.takeIf { b -> !isEnabled(b) } } != null
                // (no separate wait for the confirm box to close: clearCacheHere keeps looking for
                // Storage, which only shows once the box has gone. Speed, Ricky 17 Dec)
            }
        }
        if (clearCache) clearCacheHere(label)
        return closed
    }

    /** TV: "Clear cache" is on the App info page. Phone: it's inside "Storage & cache". */
    private suspend fun clearCacheHere(label: String) {
        val direct = find(texts.clearCache)
        if (direct != null) {
            if (isEnabled(direct) && click(direct)) {
                confirmIfAsked()
            }
            return
        }
        // the Force stop box may still be closing: Storage appears as soon as it's gone
        val storage = waitFor(1200) { find(texts.storage) ?: find(texts.clearCache) }
        if (storage != null && texts.clearCache.any { label(storage).equals(it, ignoreCase = true) }) {
            if (isEnabled(storage) && click(storage)) confirmIfAsked()
            return
        }
        if (storage == null) {
            note("$label: couldn't find Clear cache or Storage.\nScreen showed: ${screenTexts()}")
            return
        }
        if (!click(storage)) return
        val clear = waitFor(3000) { find(texts.clearCache) } ?: return
        if (isEnabled(clear) && click(clear)) {
            confirmIfAsked()
        }
    }

    /**
     * After pressing Clear cache: some phones ask to confirm, most (Samsung) don't and just grey
     * the button out. Stop waiting as soon as either happens, instead of always waiting a second.
     */
    private suspend fun confirmIfAsked() {
        // Speed (Ricky, 17 Dec: 10 apps took 13 s): Samsung clears at once with no box, so only
        // look briefly for a confirm box (other phones) instead of waiting for the button to grey out
        val seen = waitFor(350) {
            findConfirm() ?: find(texts.clearCache)?.takeIf { b -> !isEnabled(b) }
        }
        if (seen != null && isEnabled(seen) && texts.clearCache.none { label(seen).equals(it, ignoreCase = true) }) {
            click(seen)
        }
    }

    // ---------- Finding and pressing buttons ----------

    /** Button wording read from the device's own Settings app (so it works in any language). */
    private inner class Texts {
        val forceStop = settingsStrings(
            listOf("force_stop", "device_apps_app_management_force_stop"),
            listOf("Force stop", "Force Stop", "FORCE STOP")
        )
        val confirm = settingsStrings(
            // Not "Force stop" here: that would match the button we just pressed. Phone dialogs
            // are found by their standard button id instead.
            listOf("dlg_ok", "okay", "settings_ok"),
            listOf("OK", "Ok")
        )
        val clearCache = settingsStrings(
            listOf("clear_cache_btn_text", "device_apps_app_management_clear_cache"),
            listOf("Clear cache", "Clear Cache", "CLEAR CACHE")
        )
        val battery = settingsStrings(
            listOf("app_battery_usage_title", "power_usage_summary_title", "battery_label"),
            listOf("Battery", "App battery usage", "Battery usage")
        )
        val restricted = settingsStrings(
            listOf("manager_battery_usage_restricted_title", "restricted_true_label"),
            listOf("Restricted")
        )
        val allowBackground = settingsStrings(
            listOf("manager_battery_usage_allow_background_usage_title"),
            listOf("Allow background usage", "Allow background activity")
        )
        val storage = settingsStrings(
            listOf("storage_settings_for_app", "storage_settings", "storage_label", "application_size_label"),
            listOf("Storage & cache", "Storage and cache", "Storage")
        )
    }

    private val texts by lazy { Texts() }

    private fun settingsStrings(names: List<String>, fallback: List<String>): List<String> {
        val out = mutableListOf<String>()
        for (pkg in SETTINGS_PACKAGES) {
            try {
                val res = packageManager.getResourcesForApplication(pkg)
                for (n in names) {
                    val id = res.getIdentifier(n, "string", pkg)
                    if (id != 0) out.add(res.getString(id))
                }
            } catch (_: PackageManager.NameNotFoundException) {
            } catch (_: Exception) {
            }
        }
        return (out + fallback).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private fun root(): AccessibilityNodeInfo? = try {
        rootInActiveWindow
    } catch (_: Exception) {
        null
    }

    /** Every window's screen tree, the front one (e.g. a dialog) first. */
    private fun roots(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        // never search App Closer's own cover screens: only the Settings pages underneath
        fun ours(r: AccessibilityNodeInfo) = r.packageName?.toString() == packageName
        root()?.let { if (!ours(it)) out.add(it) }
        try {
            windows?.forEach { w ->
                if (w.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) return@forEach
                w.root?.let { r -> if (!ours(r) && out.none { it == r }) out.add(r) }
            }
        } catch (_: Exception) {
        }
        return out
    }

    /**
     * Walks the whole screen tree looking for matches. Done by hand because newer Settings
     * screens (e.g. Android 16 on Motorola) don't answer Android's built-in text search.
     */
    private fun walkFind(limit: Int = 50, test: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(n: AccessibilityNodeInfo?, depth: Int) {
            if (n == null || depth > 45 || out.size >= limit) return
            try {
                if (test(n)) out.add(n)
                for (i in 0 until n.childCount) walk(n.getChild(i), depth + 1)
            } catch (_: Exception) {
            }
        }
        for (r in roots()) {
            walk(r, 0)
            if (out.isNotEmpty()) break   // front window wins
        }
        return out
    }

    private fun label(n: AccessibilityNodeInfo): String =
        (n.text?.toString() ?: n.contentDescription?.toString() ?: "").trim()

    private fun onScreen(text: String): Boolean =
        walkFind(1) { label(it).contains(text, ignoreCase = true) }.isNotEmpty()

    /** Finds a node whose text is exactly one of [options]. */
    private fun find(options: List<String>): AccessibilityNodeInfo? {
        for (t in options) {
            walkFind(1) { label(it).equals(t, ignoreCase = true) }.firstOrNull()?.let { return it }
        }
        return null
    }

    /** The tappable thing a label belongs to (the text itself or a parent button/row). */
    private fun clickableOf(node: AccessibilityNodeInfo): AccessibilityNodeInfo {
        var n: AccessibilityNodeInfo? = node
        var depth = 0
        while (n != null && !n.isClickable && depth < 6) {
            n = n.parent
            depth++
        }
        return n ?: node
    }

    /** Greyed-out check that works whether the text or its parent button carries the state. */
    private fun isEnabled(node: AccessibilityNodeInfo): Boolean =
        try { node.isEnabled && clickableOf(node).isEnabled } catch (_: Exception) { true }

    /**
     * The confirm button of the "Force stop?" box (phone dialog or TV confirm screen).
     * [pressed] is where the page's own Force stop button is, so it isn't mistaken for the confirm.
     */
    private fun findConfirm(pressed: android.graphics.Rect? = null): AccessibilityNodeInfo? {
        walkFind(1) { it.viewIdResourceName == "android:id/button1" }.firstOrNull()?.let { return it }
        find(texts.confirm)?.let { return it }
        // Some phones label the confirm button "Force stop" too: take one that isn't the button we pressed
        for (t in texts.forceStop) {
            for (n in walkFind(6) { label(it).equals(t, ignoreCase = true) }) {
                val b = android.graphics.Rect()
                n.getBoundsInScreen(b)
                if (pressed == null || b != pressed) return n
            }
        }
        return null
    }

    private fun click(node: AccessibilityNodeInfo): Boolean {
        var n: AccessibilityNodeInfo? = node
        var depth = 0
        while (n != null && !n.isClickable && depth < 6) {
            n = n.parent
            depth++
        }
        return try {
            (n ?: node).performAction(AccessibilityNodeInfo.ACTION_CLICK)
        } catch (_: Exception) {
            false
        }
    }

    /** Polls the screen until [check] returns something (or time runs out). Gets elapsed ms. */
    private suspend fun <T> waitFor(timeoutMs: Long, check: (Long) -> T?): T? {
        val start = System.currentTimeMillis()
        while (true) {
            val elapsed = System.currentTimeMillis() - start
            val v = try {
                check(elapsed)
            } catch (_: Exception) {
                null
            }
            if (v != null) return v
            if (elapsed > timeoutMs) return null
            delay(POLL_MS)
        }
    }

    // ---------- Full-screen progress card ----------

    /** Presses Back until the Settings page App Closer opened is gone. */
    private suspend fun closeSettingsPage() {
        repeat(3) {
            val pkg = try { rootInActiveWindow?.packageName?.toString() } catch (_: Exception) { null }
            if (pkg == null || pkg !in SETTINGS_PACKAGES) return
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(250)
        }
    }

    private fun removeTvRow(pkg: String) {
        val row = tvRows.remove(pkg) ?: return
        tvRemaining--
        row.animate().alpha(0f).setDuration(250).withEndAction {
            (row.parent as? android.view.ViewGroup)?.removeView(row)
        }.start()
        overlay?.findViewById<TextView>(R.id.overlayCount)?.text = tr(R.string.apps_left, tvRemaining)
    }

    /** TV cover: one row per app (icon + name), like App Closer's own list. */
    private fun fillTvList(v: View, apps: List<Pair<String, String>>) {
        val list = v.findViewById<android.widget.LinearLayout>(R.id.overlayList) ?: return
        val dp = resources.displayMetrics.density
        tvRows.clear()
        tvRemaining = apps.size
        v.findViewById<TextView>(R.id.overlayCount)?.text = tr(R.string.apps_left, tvRemaining)
        for ((pkg, label) in apps) {
            val row = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_row)
                setPadding((12 * dp).toInt(), (10 * dp).toInt(), (12 * dp).toInt(), (10 * dp).toInt())
            }
            val icon = android.widget.ImageView(this).apply {
                setImageDrawable(try { packageManager.getApplicationIcon(pkg) } catch (_: Exception) { null })
            }
            row.addView(icon, android.widget.LinearLayout.LayoutParams((40 * dp).toInt(), (40 * dp).toInt()))
            val name = TextView(this).apply {
                text = label
                textSize = 18f
                setTextColor(android.graphics.Color.WHITE)
                setPadding((14 * dp).toInt(), 0, 0, 0)
            }
            row.addView(name)
            val lp = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (6 * dp).toInt() }
            list.addView(row, lp)
            tvRows[pkg] = row
        }
    }

    private fun showOverlay(apps: List<Pair<String, String>> = emptyList()) {
        if (overlay != null) return
        try {
            val v = LayoutInflater.from(this).inflate(if (isTv) R.layout.overlay_sweep_tv else R.layout.overlay_sweep, null)
            if (isTv) fillTvList(v, apps)
            v.findViewById<TextView>(R.id.overlayStatus)?.text = "$verb…"
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
            (getSystemService(WINDOW_SERVICE) as WindowManager).addView(v, params)
            overlay = v
        } catch (_: Exception) {
            overlay = null
        }
    }

    private fun overlayProgress(): android.widget.ProgressBar? = overlay?.findViewById(R.id.overlayProgress)

    private fun updateOverlay(index: Int, total: Int, label: String) {
        val v = overlay ?: return
        v.post {
            v.findViewById<TextView>(R.id.overlayStatus)?.text =
                if (isTv) tr(R.string.progress_tv, verb, label, index, total) else tr(R.string.progress_phone, verb, index, total)
            v.findViewById<TextView>(R.id.overlayApp)?.text = label
        }
    }

    private fun hideOverlay() {
        val v = overlay ?: return
        try {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(v)
        } catch (_: Exception) {
        }
        overlay = null
    }
}
