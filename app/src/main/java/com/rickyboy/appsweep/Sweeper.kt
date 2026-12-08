package com.rickyboy.appsweep

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Environment
import android.os.StatFs
import android.provider.Settings

data class SweepResult(val closed: Int, val ramFreed: Long, val cacheFreed: Long)

/**
 * Finds the launched apps and keeps the "Never close" list.
 *
 * A launched app is one that can be opened from the home screen and that Android hasn't marked as
 * stopped (FLAG_STOPPED). Android sets that flag when an app is installed and never opened, or
 * after Force stop, and clears it as soon as the app runs again. Any app can read it, so no
 * permissions are needed. The actual closing is done by [SweepAccessibilityService].
 */
class Sweeper(private val ctx: Context) {

    private val pm: PackageManager = ctx.packageManager
    private val prefs = ctx.getSharedPreferences("appsweep", Context.MODE_PRIVATE)

    // ---------- Never close list ----------

    fun neverCloseList(): Set<String> = prefs.getStringSet("protected_apps", emptySet())?.toSet() ?: emptySet()

    fun setNeverClose(pkg: String, never: Boolean) {
        val set = neverCloseList().toMutableSet()
        if (never) set.add(pkg) else set.remove(pkg)
        prefs.edit().putStringSet("protected_apps", set).apply()
    }

    // ---------- Which apps to show (the two switches) ----------

    var showYourApps: Boolean
        get() = prefs.getBoolean("show_your_apps", true)
        set(v) { prefs.edit().putBoolean("show_your_apps", v).apply() }

    var showBuiltIn: Boolean
        get() = prefs.getBoolean("show_built_in", false)
        set(v) { prefs.edit().putBoolean("show_built_in", v).apply() }

    // ---------- Scanning ----------

    /**
     * Every launched app (Never close ones included, marked), sorted by name. Built-in apps
     * (came with the phone, like Chrome and YouTube) and your own apps are filtered by the switches.
     */
    fun launchedApps(): List<RunningApp> {
        val yours = showYourApps
        val builtIn = showBuiltIn
        val never = neverCloseList()
        val skip = untouchable()
        return launchablePackages()
            .filter { it !in skip }
            .mapNotNull { pkg ->
                val info = try { pm.getApplicationInfo(pkg, 0) } catch (_: Exception) { return@mapNotNull null }
                if ((info.flags and ApplicationInfo.FLAG_STOPPED) != 0) return@mapNotNull null
                val system = isBuiltIn(info)
                if (system && !builtIn) return@mapNotNull null
                if (!system && !yours) return@mapNotNull null
                RunningApp(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString(),
                    icon = try { info.loadIcon(pm) } catch (_: Exception) { null },
                    isSystem = system,
                    isProtected = pkg in never
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    /** Label and icon for an app on the Never close list (it may not be running). */
    fun appFor(pkg: String): RunningApp? = try {
        val info = pm.getApplicationInfo(pkg, 0)
        RunningApp(
            packageName = pkg,
            label = info.loadLabel(pm).toString(),
            icon = try { info.loadIcon(pm) } catch (_: Exception) { null },
            isSystem = isBuiltIn(info),
            isProtected = true
        )
    } catch (_: Exception) {
        null
    }

    fun isStopped(pkg: String): Boolean = try {
        (pm.getApplicationInfo(pkg, 0).flags and ApplicationInfo.FLAG_STOPPED) != 0
    } catch (_: Exception) {
        true
    }

    private fun isBuiltIn(info: ApplicationInfo) =
        (info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0

    @Suppress("DEPRECATION")
    private fun launchablePackages(): Set<String> {
        val result = HashSet<String>()
        for (category in listOf(Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER)) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
            pm.queryIntentActivities(intent, 0).forEach { result.add(it.activityInfo.packageName) }
        }
        return result
    }

    /** Things that would break the device, the remote, or this app if force-stopped. Never listed. */
    @Suppress("DEPRECATION")
    fun untouchable(): Set<String> {
        val skip = hashSetOf(
            ctx.packageName, "android", "com.android.systemui",
            "com.android.phone", "com.android.shell", "com.google.android.gms",
            "com.google.android.gsf", "com.android.providers.media",
            "com.google.android.tvrecommendations", "com.google.android.apps.tv.launcherx",
            "com.google.android.tvlauncher", "com.android.bluetooth", "com.android.nfc",
            "com.google.android.inputmethod.latin", "com.google.android.katniss",
            "com.android.vending"
        )
        skip.addAll(SweepAccessibilityService.SETTINGS_PACKAGES)
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        pm.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName?.let { skip.add(it) }
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.substringBefore('/')?.let { skip.add(it) }
        return skip
    }

    // ---------- Device stats ----------

    fun memoryInfo(): ActivityManager.MemoryInfo {
        val info = ActivityManager.MemoryInfo()
        (ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
        return info
    }

    fun availableRam(): Long = memoryInfo().availMem

    fun freeStorage(): Long = StatFs(Environment.getDataDirectory().path).availableBytes
}
