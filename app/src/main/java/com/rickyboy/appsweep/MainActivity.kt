package com.rickyboy.appsweep

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App Closer's one screen: header and RAM panel, CLOSE ALL, the My apps / Built-in apps
 * switches and the launched apps box (tap it for the full list, with ✕ and Never close).
 *
 * Closing is done by [SweepAccessibilityService], which opens each app's Settings page and
 * presses Force stop. A TV without that switch on uses guided mode: App Closer opens each app's
 * page and the person presses Force stop.
 */
class MainActivity : AppCompatActivity() {


    private lateinit var sweeper: Sweeper
    private lateinit var ramGauge: RamGaugeView
    private var cleanGauge: CleanGaugeView? = null   // TV only; phones use the one combined ram
    private lateinit var ramUsedText: TextView
    private lateinit var ramFreeText: TextView
    private lateinit var appsCountText: TextView
    private lateinit var sweepButton: Button
    private lateinit var cacheButton: Button
    private lateinit var allCleanView: View
    private lateinit var resultText: TextView
    private lateinit var tvAutoButton: Button
    private lateinit var switchYourApps: SwitchCompat
    private lateinit var switchBuiltIn: SwitchCompat
    private lateinit var listHeader: TextView
    private lateinit var listHint: TextView
    private lateinit var appList: RecyclerView
    private lateinit var mainAdapter: AppAdapter
    private lateinit var cacheDoneView: View
    private var cacheDoneJob: Job? = null
    private var allAppsDialog: AlertDialog? = null
    private var allAppsAdapter: AppAdapter? = null
    private var allAppsTitle: TextView? = null
    private var neverDialog: AlertDialog? = null

    private var busy = false
    /** Available memory when the last close started, for "Before: … Now: …". */
    private var ramBeforeSweep = -1L
    /** How long to wait after a clean before reading memory, so the phone has settled. */
    private val SETTLE_MS = 3_000L
    /** The running sweep is a CLOSE ALL & CLEAN (saved to PREVIOUS CLEAN RESULTS), not one app. */
    private var sweepIsCloseAll = false
    /** What the launched apps list last showed, so it's only redrawn when something changed. */
    private var listKey: List<String> = emptyList()
    private var tvScroller: androidx.core.widget.NestedScrollView? = null   // TV only: the whole page scrolls

    /** TV: glide back to the top, with CLOSE ALL & CLEAN selected, so the screen isn't left half scrolled (Ricky). */
    private fun tvBackToTop() {
        val sc = tvScroller ?: return
        sc.post {
            // the button hides while results show, so focus something else at the top; otherwise
            // the remote's focus jumps into the list and drags the page down (Ricky's TV photo)
            if (sweepButton.visibility == View.VISIBLE) sweepButton.requestFocus()
            else findViewById<View>(R.id.historyButton)?.requestFocus()
            sc.smoothScrollTo(0, 0)
        }
    }
    private var beforeNowJob: Job? = null
    /** The last sweep only cleared cache (no Before / Now memory for that). */
    private var cacheOnly = false
    /** Free users: apps whose cache was cleared with the broom, so their ✕ is ready (Ricky's plan). */
    private val cacheCleared = mutableSetOf<String>()
    /** The app a one-app cache clear is working on. */
    private var pendingCacheApp: RunningApp? = null
    private var currentApps: List<RunningApp> = emptyList()
    private var scanJob: Job? = null
    private var autoSweepPending = false
    private var unlockDialog: AlertDialog? = null
    private var titleTaps = 0
    private var titleTapStart = 0L

    private val isTv by lazy { packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) }
    private val closerOn: Boolean get() = SweepAccessibilityService.isOn()
    /** TV without the Accessibility switch: App Closer opens each app's page, you press Force stop. */
    private val tvGuided: Boolean get() = isTv && !closerOn

    // Guided closing state (TV)
    private var guidedActive = false
    private val guidedQueue = ArrayDeque<RunningApp>()
    private var guidedCurrent: RunningApp? = null
    private var guidedTotal = 0
    private var guidedClosed = 0
    private var guidedRamBefore = 0L
    private var guidedNextJob: Job? = null

    private val onCloserReady: () -> Unit = {
        runOnUiThread {
            if (!isFinishing) {
                updateButtons()
                refresh()
            }
        }
    }

    // ---------- Lifecycle ----------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        keepClearOfSystemBars { searchMode(it) }
        // longer languages (German, French…) shrink to fit on one line instead of wrapping or cutting off
        for (id in intArrayOf(R.id.sweepButton, R.id.resultsTab, R.id.cacheButton,
                R.id.listHeader, R.id.autoStartLink)) {
            findViewById<TextView>(id)?.let { fitOneLine(it) }
        }
        sweeper = Sweeper(applicationContext)

        ramGauge = findViewById(R.id.ramGauge)
        cleanGauge = null   // no layout has the second dial any more (TV has the phone look)
        if (cleanGauge == null) ramGauge.showBurst = true
        ramUsedText = findViewById(R.id.ramUsedText)
        ramFreeText = findViewById(R.id.ramFreeText)
        appsCountText = findViewById(R.id.appsCountText)
        sweepButton = findViewById(R.id.sweepButton)
        cacheButton = findViewById(R.id.cacheButton)
        allCleanView = findViewById(R.id.allCleanView)
        if (findViewById<View>(R.id.historyButton) != null) useBadgeButton()
        resultText = findViewById(R.id.resultText)
        tvAutoButton = findViewById(R.id.tvAutoButton)
        switchYourApps = findViewById(R.id.switchYourApps)
        switchBuiltIn = findViewById(R.id.switchBuiltIn)
        findViewById<View>(R.id.builtInLabel)?.setOnClickListener { switchBuiltIn.toggle() }
        listHeader = findViewById(R.id.listHeader)
        if (findViewById<View>(R.id.historyButton) != null) switchesIntoListHeader()
        listHint = findViewById(R.id.listHint)
        appList = findViewById(R.id.appList)
        cacheDoneView = findViewById(R.id.cacheDoneView)
        // Close All now clears cache too, so the separate CLEAR CACHE button is hidden (Ricky)
        (cacheButton.parent as View).visibility = View.GONE
        // The launched apps box: every app as a folder row; only this list scrolls (Ricky)
        mainAdapter = AppAdapter(
            onTap = { showOptions(it) },
            onClose = { closeOne(it) },
            onNever = { setNeverClose(it, !it.isProtected) },
            onCache = { clearCache(it) },
            isPro = { Unlock.isUnlocked(this) },
            cacheCleared = { it.packageName in cacheCleared },
            folders = true
        )
        appList.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        appList.adapter = mainAdapter
        appList.itemAnimator = null
        findViewById<View>(R.id.neverLink).setOnClickListener { showNeverCloseDialog() }

        // Header: ? help, title (7 taps = test unlock), red ✕
        findViewById<Button>(R.id.helpButton)?.setOnClickListener { showHelp() }   // TV header
        findViewById<View>(R.id.guideButton)?.setOnClickListener { showHelp() }
        findViewById<android.widget.ImageView>(R.id.languageButton)?.apply {
            // Ricky's new button (17 Dec): the letters of the language in use (EN, DE…) in the big circle
            setImageResource(Language.iconRes(this@MainActivity))
            setOnClickListener { Language.showPicker(this@MainActivity) { setImageResource(Language.iconFor(it)) } }
        }
        findViewById<View>(R.id.resultsTab)?.setOnClickListener { showCleanHistory() }
        // phones: the green graph button under the GB box replaces the green tab behind Close All (Ricky).
        // TV keeps the tab (its header has no graph button).
        findViewById<View>(R.id.historyButton)?.let {
            it.setOnClickListener { showCleanHistory() }
            findViewById<View>(R.id.resultsTab)?.visibility = View.GONE
        }
        // TV only: Ricky's purple folder button opens Downloads to delete files (hidden on tablets)
        findViewById<View>(R.id.downloadsButton)?.let {
            it.visibility = if (isTv) View.VISIBLE else View.GONE
            it.setOnClickListener { openDownloads() }
        }
        if (findViewById<View>(R.id.tvHeaderLeft) == null) findViewById<TextView>(R.id.autoStartLink)?.apply {
            // phones keep the previous look (Ricky, 11 Dec): just the bell and the words
            text = iconText("[bell]  " + getString(R.string.autostart_link), 18f)
            setOnClickListener { showAutoStartTips() }
        } else findViewById<TextView>(R.id.autoStartLink)?.apply {
            // TV: a padded banner at the bottom (tidy look, Ricky 11 Dec): "🔔 Annoyed by auto-starting apps? Fix it ›"
            val fix = getString(R.string.autostart_fix) + " ›"
            text = android.text.SpannableStringBuilder(iconText("[bell]  " + getString(R.string.autostart_link) + "  ", 18f)).apply {
                val at = length
                append(fix)
                setSpan(android.text.style.ForegroundColorSpan(Hud.CYAN), at, length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            setTextColor(0xFFE6F7FF.toInt())
            background = tidyCard(12f)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            (layoutParams as? android.view.ViewGroup.MarginLayoutParams)?.topMargin = dp(8)
            setOnClickListener { showAutoStartTips() }
        }
        // TV: ? Help sits on the bottom bar, on the left, with the auto-start link on the right (Ricky)
        findViewById<Button>(R.id.helpButton)?.let { help ->
            val link = findViewById<TextView>(R.id.autoStartLink)
            val bar = link.parent as android.view.ViewGroup
            val at = bar.indexOfChild(link)
            bar.removeView(link)
            val headerBox = help.parent as android.view.ViewGroup
            val helpAt = headerBox.indexOfChild(help)
            headerBox.removeView(help)
            // TV: the wide "Make closing automatic" bar becomes a small "Initial Setup" button where Help was.
            // It still only shows until setup is done (tvGuided), then disappears (Ricky)
            findViewById<Button>(R.id.tvAutoButton)?.let { setup ->
                (setup.parent as android.view.ViewGroup).removeView(setup)
                setup.text = getString(R.string.initial_setup)
                setup.minHeight = 0
                setup.minWidth = 0
                setup.setPadding(dp(16), 0, dp(16), 0)
                headerBox.addView(setup, helpAt, android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)).apply { topMargin = dp(6) })
            }
            val row = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(0, dp(6), 0, 0)
            }
            row.addView(help, android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)))
            row.addView(View(this), android.widget.LinearLayout.LayoutParams(0, 1, 1f))
            link.gravity = android.view.Gravity.END or android.view.Gravity.CENTER_VERTICAL
            link.setPadding(dp(26), dp(12), dp(26), dp(12))   // plenty of room inside the fire outline (Ricky)
            findViewById<View>(R.id.neverLink).setPadding(dp(22), dp(10), dp(22), dp(10))
            row.addView(link, android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
            bar.addView(row, at, android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
            // TV: the whole screen scrolls down to the apps, all shown in full (Ricky: scrolling inside
            // the list doesn't work well with a remote). On phones only the list scrolls.
            val root = findViewById<android.widget.FrameLayout>(R.id.mainScroll)
            val page = root.getChildAt(0)
            root.removeView(page)
            val scroller = androidx.core.widget.NestedScrollView(this).apply {
                isFillViewport = true
                isVerticalScrollBarEnabled = true
            }
            tvScroller = scroller
            scroller.addView(page, android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
            root.addView(scroller, 0, android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT))
            for (id in intArrayOf(R.id.listPanel, R.id.appList)) {
                val v = findViewById<View>(id)
                v.layoutParams = (v.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
                    height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                    weight = 0f
                }
            }
            appList.isNestedScrollingEnabled = false
            // TV / tablet now has the phone's look (Ricky, 10 Dec): the switches sit beside the LAUNCHED APPS
            // heading as "My Apps [t][t] Built-In". Only an old TV layout without the graph button keeps
            // the words before each toggle, centred.
            if (findViewById<View>(R.id.historyButton) == null) {
                // TV keeps the words before each toggle (the remote's fire outline goes round words and toggle)
                switchBuiltIn.text = getString(R.string.built_in_apps)
                findViewById<View>(R.id.builtInLabel)?.visibility = View.GONE
                // TV: My apps and Built-in apps close together in the middle, not stretched across the screen (Ricky)
                (findViewById<View>(R.id.switchYourApps).parent as? android.widget.LinearLayout)?.gravity =
                    android.view.Gravity.CENTER
                for ((id, gapEnd) in listOf(R.id.switchYourApps to dp(56), R.id.switchBuiltIn to 0)) {
                    val sw = findViewById<View>(id)
                    sw.layoutParams = (sw.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
                        width = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                        weight = 0f
                        marginEnd = gapEnd
                    }
                    (sw as? androidx.appcompat.widget.SwitchCompat)?.switchPadding = dp(14)
                    sw.setPadding(dp(22), dp(4), dp(18), dp(4))   // room for the fire outline round words and toggle
                }
            } else {
                // room for the remote's fire outline round each toggle
                for (id in intArrayOf(R.id.switchYourApps, R.id.switchBuiltIn))
                    findViewById<View>(id)?.setPadding(dp(8), dp(4), dp(8), dp(4))
            }
        }
        findViewById<View>(R.id.closeX)?.setOnClickListener {
            // ask first, so App Closer isn't shut by a stray tap
            AlertDialog.Builder(this)
                .setTitle(R.string.exit_title)
                .setMessage(R.string.exit_msg)
                .setPositiveButton(R.string.btn_close) { _, _ ->
                    // straight to the home screen, so nothing App Closer opened is left showing
                    try {
                        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {
                    }
                    finishAndRemoveTask()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }
        findViewById<View>(R.id.appTitle)?.setOnClickListener { titleTapped() }

        sweepButton.setOnClickListener { sweepAll() }
        cacheButton.setOnClickListener { clearAllCaches() }
        tvAutoButton.setOnClickListener { showTvAutoSteps() }

        // At least one switch always stays on: with both off the list would be empty, and that could
        // look like the phone is fully clean when it isn't (Ricky). An old setting with both off is fixed here.
        if (!sweeper.showYourApps && !sweeper.showBuiltIn) sweeper.showYourApps = true
        switchYourApps.isChecked = sweeper.showYourApps
        switchBuiltIn.isChecked = sweeper.showBuiltIn
        switchYourApps.setOnCheckedChangeListener { sw, on ->
            if (!on && !switchBuiltIn.isChecked) { sw.isChecked = true; toast(getString(R.string.one_switch_on)); return@setOnCheckedChangeListener }
            sweeper.showYourApps = on; refresh()
        }
        switchBuiltIn.setOnCheckedChangeListener { sw, on ->
            if (!on && !switchYourApps.isChecked) { sw.isChecked = true; toast(getString(R.string.one_switch_on)); return@setOnCheckedChangeListener }
            sweeper.showBuiltIn = on; refresh()
        }
        paintChips()

        applyHudTheme()
        SweepAccessibilityService.readyListeners.add(onCloserReady)

        updateMemory()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // RAM every 2 s, app list every 4 s. No refresh button needed.
                var tick = 0
                while (true) {
                    updateMemory()
                    if (tick % 2 == 1 && !busy) refresh(silent = true)
                    tick++
                    delay(2000)
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { EasySweep.closedNow.collect { pkg -> removeFromList(pkg) } }
                EasySweep.state.collect { st ->
                    if (st.running) gaugeProgress(st.percent.toFloat())
                    val r = st.result
                    if (r != null) {
                        EasySweep.state.value = st.copy(result = null, report = "")
                        gaugeFinish()
                        showSweepDone(r, failed = EasySweep.failedPkgs.size)
                        if (r.closed == 0 && !cacheOnly && st.report.isNotBlank()) showReport(st.report)
                    }
                }
            }
        }
        autoSweepPending = intent?.getBooleanExtra("auto_sweep", false) == true

        // App Closer Pro: restore any past purchase and fetch the price
        Unlock.onUnlocked = {
            unlockDialog?.dismiss()
            updateSweepLabel()
            toast(getString(R.string.pro_unlocked_thanks))
        }
        Unlock.connect(this)
        if (intent?.getBooleanExtra("show_unlock", false) == true) sweepButton.post { showUnlock(reason = intent?.getStringExtra("unlock_reason")) }
        sweepButton.requestFocus() // TV remote starts on the big button
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("show_unlock", false)) showUnlock(reason = intent.getStringExtra("unlock_reason"))
        if (intent.getBooleanExtra("auto_sweep", false)) {
            autoSweepPending = true
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        // Android sometimes applies a new language after the screen is rebuilt: check the letters again
        findViewById<ImageView>(R.id.languageButton)?.setImageResource(Language.iconRes(this))
        updateMemory()
        if (guidedActive) {
            onGuidedReturn()
            return
        }
        updateButtons()
        continueSetup()
        if (!busy) refresh()
    }

    override fun onDestroy() {
        SweepAccessibilityService.readyListeners.remove(onCloserReady)
        super.onDestroy()
    }

    // ---------- Setup: the one Accessibility step, asked for when it's needed ----------

    private val prefs by lazy { getSharedPreferences("appsweep", Context.MODE_PRIVATE) }

    /** Which setup step to show when the person comes back from Settings (0 = none). */
    private var setupStep: Int
        get() = prefs.getInt("setup_step", 0)
        set(v) { prefs.edit().putInt("setup_step", v).apply() }

    private var setupDialog: AlertDialog? = null

    private fun updateButtons() {
        tvAutoButton.visibility = if (tvGuided && !busy) View.VISIBLE else View.GONE
        updateSweepLabel()
    }

    /** Phones: true if closing can go ahead; otherwise starts the short setup and returns false. */
    private fun readyToClose(): Boolean {
        if (closerOn) return true
        if (isTv) return false
        showSetupIntro()
        return false
    }

    /** Like KillApps: one short box explaining why, then straight to the switch. */
    private fun showSetupIntro() {
        if (setupDialog?.isShowing == true) return
        // Ricky (11 Dec): Android can list App Closer as on while it isn't running (and Settings shows it
        // off). Never just say "starting up": take them straight back to Accessibility to switch it on.
        if (SweepAccessibilityService.isEnabledInSettings(this)) { reopenSwitch(); return }
        showAccessibilityDisclosure { if (needsRestrictedUnlock()) showSetupStep(1) else openSwitch() }
    }

    /** They agreed before but the service isn't running: straight to Accessibility to switch it off and on. */
    private fun reopenSwitch() {
        if (!isTv) {
            setupStep = 9
            prefs.edit().putBoolean("setup_pending", true).apply()
        }
        openAccessibilitySettings()
        Toast.makeText(this, getString(R.string.switch_off_on), Toast.LENGTH_LONG).show()
    }

    /**
     * Google Play's "prominent disclosure" for the Accessibility service (phone and TV). Play requires it
     * to be shown in the app before the switch, on its own (not mixed with other privacy text), to say
     * what the service reads and what is done with it, and to need a tap to agree.
     * Saying no just closes it; it's shown again next time closing is tried. Keep it in step with the
     * Play Console Accessibility declaration and the privacy policy (docs/PRIVACY.md).
     */
    private fun showAccessibilityDisclosure(onAgree: () -> Unit) {
        setupDialog = AlertDialog.Builder(this)
            .setIcon(R.mipmap.ic_launcher)
            .setTitle(R.string.a11y_title)
            .setMessage(
                getString(R.string.a11y_body)
            )
            .setPositiveButton(R.string.btn_agree) { _, _ -> onAgree() }
            .setNegativeButton(R.string.btn_no_thanks) { _, _ -> setupStep = 0 }
            .show()
    }

    /** Opens Accessibility for the last step: switch App Closer on. It comes back by itself. */
    private fun openSwitch() {
        setupStep = 9
        prefs.edit().putBoolean("setup_pending", true).apply()
        openAccessibilitySettings()
        toast(getString(R.string.tap_switch_on))
    }

    /**
     * Copies installed from a download (not the Play Store) on Android 13+: Android blocks the
     * switch until "Allow restricted settings" is on, and that option only appears after you've
     * tried the switch once. Play Store copies skip all this: for them it's just the switch.
     * Three short steps, one at a time. Coming back from Settings always moves on to the next step
     * (Android doesn't reliably tell apps whether step 2 worked), and step 3 offers step 2 again
     * if the switch still won't turn on.
     */
    private fun showSetupStep(step: Int) {
        setupDialog?.dismiss()
        val d = resources.displayMetrics.density
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((22 * d).toInt(), (8 * d).toInt(), (22 * d).toInt(), 0)
        }
        fun say(text: String) = box.addView(TextView(this).apply {
            this.text = text
            textSize = 16f
            setLineSpacing(4 * d, 1f)
            setTextColor(getColor(R.color.text_main))
            setPadding(0, (8 * d).toInt(), 0, (4 * d).toInt())
        })
        val title: String
        val button: String
        when (step) {
            1 -> {
                title = getString(R.string.step_of_3, 1)
                button = getString(R.string.open_accessibility)
                say(getString(R.string.setup1_a))
                box.addView(greyedOutPicture(), LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (8 * d).toInt(); bottomMargin = (4 * d).toInt() })
                say(getString(R.string.setup1_b))
            }
            2 -> {
                title = getString(R.string.step_of_3, 2)
                button = getString(R.string.open_app_info)
                say(getString(R.string.setup2))
            }
            else -> {
                title = getString(R.string.step_of_3, 3)
                button = getString(R.string.open_accessibility)
                say(getString(R.string.setup3))
            }
        }
        setupDialog = AlertDialog.Builder(this)
            .setIcon(R.mipmap.ic_launcher)
            .setTitle(title)
            .setView(android.widget.ScrollView(this).apply { addView(box) })
            .setPositiveButton(button) { _, _ ->
                when (step) {
                    1 -> {
                        setupStep = 2
                        openAccessibilitySettings()
                    }
                    2 -> {
                        setupStep = 3
                        openSettingsUri(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName")
                    }
                    else -> openSwitch()
                }
            }
            .setNegativeButton(R.string.btn_cancel) { _, _ -> setupStep = 0 }
            .setCancelable(false)
            .show()
    }

    /** A copy of App Closer's greyed-out row in Accessibility, with a finger pointing at it. */
    private fun greyedOutPicture(): View {
        val d = resources.displayMetrics.density
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_settings_mock)
            setPadding((16 * d).toInt(), (14 * d).toInt(), (16 * d).toInt(), (14 * d).toInt())
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.mipmap.ic_launcher)
                alpha = 0.4f
            }, LinearLayout.LayoutParams((36 * d).toInt(), (36 * d).toInt()).apply { marginEnd = (14 * d).toInt() })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(this@MainActivity).apply {
                    text = "App Closer"
                    textSize = 17f
                    typeface = android.graphics.Typeface.SANS_SERIF
                    setTextColor(0x80FFFFFF.toInt())
                })
                addView(TextView(this@MainActivity).apply {
                    text = getString(R.string.restricted_setting)
                    textSize = 13f
                    typeface = android.graphics.Typeface.SANS_SERIF
                    setTextColor(0x66FFFFFF)
                })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(TextView(this@MainActivity).apply {
                text = "👆"
                textSize = 26f
            })
        }
    }

    /** Back from Settings in the middle of setup: show the next step, or say it's done. */
    private fun continueSetup() {
        val step = setupStep
        if (step == 0) return
        if (closerOn || SweepAccessibilityService.isEnabledInSettings(this)) {
            setupStep = 0
            prefs.edit().putBoolean("setup_pending", false).apply()
            setupDialog?.dismiss()
            AlertDialog.Builder(this)
                .setIcon(R.mipmap.ic_launcher)
                .setTitle(R.string.all_set_title)
                .setMessage(R.string.all_set_msg)
                .setPositiveButton(R.string.btn_ok, null)
                .show()
            return
        }
        when (step) {
            2 -> showSetupStep(2)
            3 -> showSetupStep(3)
            else -> {
                // came back from the switch without turning it on
                setupDialog?.dismiss()
                setupStep = 0
                prefs.edit().putBoolean("setup_pending", false).apply()
                val b = AlertDialog.Builder(this)
                    .setIcon(R.mipmap.ic_launcher)
                    .setTitle(R.string.not_on_title)
                    .setNegativeButton(R.string.btn_cancel, null)
                if (needsRestrictedUnlock()) {
                    b.setMessage(R.string.not_on_greyed)
                        .setPositiveButton(R.string.go_to_step2) { _, _ -> showSetupStep(2) }
                        .setNeutralButton(R.string.btn_try_again) { _, _ -> openSwitch() }
                } else {
                    b.setMessage(R.string.not_on_msg)
                        .setPositiveButton(R.string.btn_try_again) { _, _ -> openSwitch() }
                }
                setupDialog = b.show()
            }
        }
    }

    /**
     * Android 13+ blocks Accessibility for apps installed from a download (not the Play Store)
     * until "Allow restricted settings" is turned on.
     */
    private fun needsRestrictedUnlock(): Boolean {
        if (isTv || Build.VERSION.SDK_INT < 33 || Unlock.installedFromPlay(this)) return false
        return try {
            val ops = getSystemService(android.app.AppOpsManager::class.java)
            val mode = ops.unsafeCheckOpNoThrow("android:access_restricted_settings", applicationInfo.uid, packageName)
            mode == android.app.AppOpsManager.MODE_ERRORED || mode == android.app.AppOpsManager.MODE_IGNORED
        } catch (_: Exception) {
            true   // can't tell: show the extra steps, they do no harm
        }
    }

    // ---------- The list ----------

    private fun refresh(silent: Boolean = false) {
        if (silent && scanJob?.isActive == true) return
        scanJob?.cancel()
        scanJob = lifecycleScope.launch {
            val apps = withContext(Dispatchers.IO) { sweeper.launchedApps() }
            showList(apps)
            // (the Pinned Apps pop-up isn't rebuilt here: its pins update in place, and an
            // unpinned app stays in it, darkened, until it closes)
            if (autoSweepPending && !busy) {
                autoSweepPending = false
                sweepAll()
            }
        }
    }

    companion object {
        /** The Play Store ID test copies had before 11 Dec 2026 */
        private const val OLD_PACKAGE = "com.rickyboy.appsweep"
        /** Most folders drawn behind the front one; the "+ N" label always gives the real count. */
        const val MAX_STACK = 8
        /** User guide headings: the blue of the ? button. */
        val GUIDE_BLUE = android.graphics.Color.rgb(58, 168, 242)
        /** The word Pro, always next to the gold padlock. */
        val PRO_GOLD = android.graphics.Color.rgb(242, 184, 37)
    }

    private fun showList(apps: List<RunningApp>) {
        currentApps = apps
        val closable = apps.count { !it.isProtected }
        appsCountText.text = colored(getString(R.string.launched_apps) + ": ", 0, "${apps.size}", Hud.CYAN)
        listHeader.text = if (apps.isEmpty()) colored(getString(R.string.launched_apps) + " ", 0, "[ 0 ]", Hud.CYAN)
            else colored(getString(R.string.launched_apps) + " ", 0, "[ ${apps.size} ]", Hud.CYAN)
        findViewById<TextView>(R.id.neverLink).text = if (searchBox != null)
            colored(getString(R.string.pinned_apps) + " ", 0, "[ ${sweeper.neverCloseList().size} ]", Hud.CYAN)
            else colored(getString(R.string.never_close_caps) + " ", 0, "[ ${sweeper.neverCloseList().size} ]", Hud.CYAN)
        // the search bar (phones): only the apps whose names match one of the words (comma = several)
        val shown = if (searchTerms.isEmpty()) apps
            else apps.filter { a -> searchTerms.any { a.label.contains(it, ignoreCase = true) } }
        val hint = when {
            !sweeper.showYourApps && !sweeper.showBuiltIn ->
                getString(R.string.empty_switches_off)
            apps.isEmpty() -> getString(R.string.empty_none)
            shown.isEmpty() -> getString(R.string.search_no_match)
            closable == 0 -> getString(R.string.empty_all_protected)
            else -> null
        }
        listHint.text = hint ?: ""
        listHint.visibility = if (hint == null) View.GONE else View.VISIBLE
        // only redraw the list when it changed, so the scroll bar doesn't flash on every refresh (Ricky)
        val key = shown.map { "${it.packageName}|${it.isProtected}" }
        if (key != listKey) {
            listKey = key
            mainAdapter.items = shown
            if (closable == 0) tvBackToTop()   // nothing left to close: back to the top on TV
        }
        // keep the pop-up live while it's open
        allAppsAdapter?.items = apps
        allAppsTitle?.text = colored(getString(R.string.launched_apps) + " ", 0, "[ ${apps.size} ]", Hud.CYAN)
        if (apps.isEmpty()) allAppsDialog?.dismiss()
    }

    /** The pop-up in the middle of the screen with every launched app. */
    private fun showAllApps() {
        if (currentApps.isEmpty()) return
        val d = resources.displayMetrics.density
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Hud.panel(this@MainActivity)
            setPadding((14 * d).toInt(), (12 * d).toInt(), (14 * d).toInt(), (10 * d).toInt())
        }
        val title = TextView(this).apply {
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@MainActivity, R.font.rajdhani_bold)
            textSize = 19f
            letterSpacing = 0.06f
            setTextColor(getColor(R.color.text_main))
        }
        box.addView(title)
        box.addView(TextView(this).apply {
            // the same round ✕ and gold pin pictures as on each row
            text = iconText(if (Unlock.isUnlocked(this@MainActivity)) getString(R.string.popup_hint_pro)
                else getString(R.string.popup_hint_free), 16f)
            textSize = 13f
            setTextColor(getColor(R.color.text_dim))
            setPadding(0, (2 * d).toInt(), 0, (6 * d).toInt())
        })
        val popAdapter = AppAdapter(
            onTap = { showOptions(it) },
            onClose = { closeOne(it) },
            onNever = { setNeverClose(it, !it.isProtected) },
            onCache = { clearCache(it) },
            isPro = { Unlock.isUnlocked(this) },
            cacheCleared = { it.packageName in cacheCleared }
        )
        val list = RecyclerView(this).apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@MainActivity)
            adapter = popAdapter
            itemAnimator = null
        }
        // tall enough for a long list, but never taller than ~60% of the screen
        val maxH = (resources.displayMetrics.heightPixels * 0.6f).toInt()
        box.addView(object : FrameLayout(this) {
            override fun onMeasure(w: Int, h: Int) {
                super.onMeasure(w, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST))
            }
        }.apply { addView(list) }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        box.addView(Button(this).apply {
            text = getString(R.string.btn_done)
            isAllCaps = false
            textSize = 16f
            stateListAnimator = null
            setTextColor(getColor(R.color.text_main))
            background = Hud.button(this@MainActivity, Hud.CYAN)
            setOnClickListener { allAppsDialog?.dismiss() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (48 * d).toInt()).apply {
            topMargin = (10 * d).toInt()
        })
        box.addView(Button(this).apply {
            text = colored(getString(R.string.never_close_list) + "  ", 0, "[ ${sweeper.neverCloseList().size} ]", Hud.CYAN)
            isAllCaps = false
            textSize = 14f
            stateListAnimator = null
            setTextColor(getColor(R.color.text_dim))
            background = null
            setOnClickListener { showNeverCloseDialog() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (44 * d).toInt()).apply {
            topMargin = (4 * d).toInt()
        })
        val dialog = AlertDialog.Builder(this).setView(box).create()
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        dialog.setOnDismissListener {
            if (allAppsDialog === dialog) {
                allAppsDialog = null
                allAppsAdapter = null
                allAppsTitle = null
            }
        }
        allAppsDialog = dialog
        allAppsAdapter = popAdapter
        allAppsTitle = title
        popAdapter.items = currentApps
        title.text = colored(getString(R.string.launched_apps) + " ", 0, "[ ${currentApps.size} ]", Hud.CYAN)
        dialog.show()
    }

    /** Drops an app from the list the moment it's closed. */
    private fun removeFromList(pkg: String) {
        if (currentApps.none { it.packageName == pkg }) return
        showList(currentApps.filter { it.packageName != pkg })
    }

    /** Keeps the Never close pop-up up to date if it's open. */
    private fun showNeverClose() {
        if (neverDialog?.isShowing == true) {
            neverDialog?.dismiss()
            showNeverCloseDialog()
        }
    }

    /** Pop-up with each protected app and a Remove button. */
    private fun showNeverCloseDialog() {
        val apps = sweeper.neverCloseList().mapNotNull { sweeper.appFor(it) }.sortedBy { it.label.lowercase() }
        val d = resources.displayMetrics.density
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Hud.panel(this@MainActivity)
            setPadding((14 * d).toInt(), (12 * d).toInt(), (14 * d).toInt(), (10 * d).toInt())
        }
        box.addView(TextView(this).apply {
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@MainActivity, R.font.rajdhani_bold)
            textSize = 19f
            letterSpacing = 0.06f
            setTextColor(getColor(R.color.text_main))
            text = colored(getString(R.string.pinned_apps) + " ", 0, "[ ${apps.size} ]", Hud.CYAN)
            pinnedTitle = this
        })
        box.addView(TextView(this).apply {
            text = if (apps.isEmpty()) {
                iconText(getString(R.string.pinned_apps_empty), 16f)
            } else {
                getString(R.string.pinned_apps_skips)
            }
            textSize = 13f
            setTextColor(getColor(R.color.text_dim))
            setPadding(0, (2 * d).toInt(), 0, (4 * d).toInt())
        })
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (app in apps) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = Hud.row(this@MainActivity)
                setPadding((12 * d).toInt(), (8 * d).toInt(), (8 * d).toInt(), (8 * d).toInt())
            }
            row.addView(ImageView(this).apply {
                setImageDrawable(app.icon)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams((36 * d).toInt(), (36 * d).toInt()))
            row.addView(TextView(this).apply {
                text = app.label
                textSize = 16f
                setTextColor(getColor(R.color.text_main))
                setPadding((12 * d).toInt(), 0, (8 * d).toInt(), 0)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            // Ricky (17 Dec): no Unpin button, just the pin. Yellow = pinned, darkened = unpinned.
            // Tapping a yellow pin asks "Are you sure?"; a darkened one pins the app again.
            // The app stays in this list until the pop-up closes, so a mistake is one tap to undo.
            row.addView(ImageView(this).apply {
                setImageResource(R.drawable.ic_pin)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(10), dp(10), dp(10), dp(10))
                isClickable = true
                isFocusable = true
                var pinned = true
                paintPin(this, pinned, app.label)
                setOnClickListener {
                    if (pinned) confirmUnpin(app) {
                        pinned = false
                        paintPin(this, false, app.label)
                        countTitle()
                    } else {
                        pinned = true
                        sweeper.setNeverClose(app.packageName, true)
                        toast(getString(R.string.will_never_close, app.label))
                        showList(currentApps.map { if (it.packageName == app.packageName) it.copy(isProtected = true) else it })
                        paintPin(this, true, app.label)
                        countTitle()
                    }
                }
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            rows.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (6 * d).toInt() })
        }
        val maxH = (resources.displayMetrics.heightPixels * 0.6f).toInt()
        box.addView(object : android.widget.ScrollView(this) {
            override fun onMeasure(w: Int, h: Int) {
                super.onMeasure(w, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST))
            }
        }.apply { addView(rows) }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        box.addView(Button(this).apply {
            text = getString(R.string.btn_done)
            isAllCaps = false
            textSize = 16f
            stateListAnimator = null
            setTextColor(getColor(R.color.text_main))
            background = Hud.button(this@MainActivity, Hud.CYAN)
            setOnClickListener { neverDialog?.dismiss() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (48 * d).toInt()).apply {
            topMargin = (10 * d).toInt()
        })
        val dialog = AlertDialog.Builder(this).setView(box).create()
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        dialog.setOnDismissListener { if (neverDialog === dialog) neverDialog = null }
        neverDialog = dialog
        dialog.show()
    }

    private var pinnedTitle: TextView? = null

    /** The Pinned Apps pop-up's title count, after a pin is tapped. */
    private fun countTitle() {
        pinnedTitle?.text = colored(getString(R.string.pinned_apps) + " ", 0, "[ ${sweeper.neverCloseList().size} ]", Hud.CYAN)
    }

    /** The pin in the Pinned Apps pop-up: yellow when pinned, darkened when not. */
    private fun paintPin(v: ImageView, pinned: Boolean, label: String) {
        if (pinned) {
            v.clearColorFilter()
            v.imageAlpha = 255
        } else {
            v.colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0f) })
            v.imageAlpha = 90
        }
        v.contentDescription = if (pinned) getString(R.string.unpin_desc, label) else getString(R.string.cd_pin, label)
    }

    /** "Are you sure? Yes / No" before an app is unpinned (Ricky). The pop-up stays open. */
    private fun confirmUnpin(app: RunningApp, onUnpinned: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(R.string.are_you_sure)
            .setMessage(getString(R.string.unpin_sure, app.label))
            .setPositiveButton(R.string.btn_yes) { _, _ ->
                sweeper.setNeverClose(app.packageName, false)
                toast(getString(R.string.removed_never, app.label))
                showList(currentApps.map { if (it.packageName == app.packageName) it.copy(isProtected = false) else it })
                onUnpinned()
            }
            .setNegativeButton(R.string.btn_no, null)
            .show()
    }

    // ---------- CLOSE ALL ----------

    private fun sweepAll() {
        if (busy) return
        // locked (free Close All used): any tap on the badge or its countdown opens the paywall first
        if (!Unlock.canClean(this)) {
            showUnlock(cache = false)
            return
        }
        if (!isTv && !readyToClose()) return
        val targets = currentApps.filter { !it.isProtected }
        if (targets.isEmpty()) {
            toast(getString(R.string.no_apps_to_close))
            return
        }
        if (tvGuided) {
            countFreeClean()
            startGuided(targets)
            return
        }
        val svc = SweepAccessibilityService.instance ?: return
        cacheOnly = false
        startSweepUi()
        sweepIsCloseAll = true
        // Close All clears each app's cache and force stops it, in one visit to its App info page
        if (svc.sweep(targets.map { it.packageName to it.label }, forceStop = true, clearCache = true)) {
            countFreeClean()
        } else {
            endSweepUi()
        }
    }

    /** Just the words: no text under CLOSE ALL or CLEAR CACHE (Ricky). Free counts show as toasts. */
    private fun updateSweepLabel() {
        if (busy) return
        sweepButton.text = getString(R.string.close_all_clean)
        cacheButton.text = getString(R.string.clear_cache_caps)
        updateFreeCountdown()
    }

    private var countdownJob: Job? = null

    /**
     * Free users who've used their free Close All: the badge goes grey and still, with a gold padlock
     * pill counting down to the next free one (Ricky: make free annoying enough to buy Pro). Tapping
     * it opens the Pro screen. Updates every minute.
     */
    private fun updateFreeCountdown() {
        countdownJob?.cancel()
        val b = badge ?: return   // phones only; TV keeps its wide button
        // TV (Ricky, 11 Dec): 3 free uses in total, then the button is Pro only, no countdown
        val tvLocked = Unlock.tvPlan(this) && !Unlock.canClean(this)
        val next = if (Unlock.isUnlocked(this) || Unlock.tvPlan(this)) 0L else Unlock.nextFreeCleanAt(this)
        b.lockedLabel = when {
            tvLocked -> getString(R.string.pro_only_pill)
            next > 0 -> getString(R.string.free_again_in, timeLeft(next - System.currentTimeMillis()))
            else -> null
        }
        val locked = b.lockedLabel != null
        // the countdown sits UNDER the badge (Ricky): the button grows taller by the pill and the gap
        // below it shrinks by the same, so the list doesn't move
        val pill = if (locked) (badgeSize * CloseAllBadgeDrawable.PILL_SPACE).toInt() else 0
        if (pill != badgePill) {
            val delta = pill - badgePill
            badgePill = pill
            sweepButton.layoutParams = sweepButton.layoutParams.apply { height = badgeSize + pill }
            if (delta != 0) applyBadgeGap()
            // TV: a round focus ring for the badge alone; a rounded box once the countdown is under it
            if (isTv) sweepButton.foreground = FireFocusDrawable(resources.displayMetrics.density, round = pill == 0)
        }
        sweepButton.invalidate()
        if (next > 0) countdownJob = lifecycleScope.launch {
            delay(60_000)
            if (!busy) updateFreeCountdown()
        }
    }

    /** "2d 14h", "5h 20m" or "12m", rounded up so it never says 0. */
    private fun timeLeft(ms: Long): String {
        val mins = ((ms + 59_999) / 60_000).coerceAtLeast(1)
        val d = mins / (24 * 60)
        val h = (mins / 60) % 24
        val m = mins % 60
        return when {
            d > 0 -> getString(R.string.time_dh, d.toInt(), h.toInt())
            h > 0 -> getString(R.string.time_hm, h.toInt(), m.toInt())
            else -> getString(R.string.time_m, m.toInt())
        }
    }

    /**
     * Free users closing apps one at a time (broom, then ✕): once a day, after 3 or more, a gentle
     * "that's a lot of taps" with Get Pro. Never blocks anything.
     */
    private fun maybeTapNudge(closed: Int) {
        if (Unlock.isUnlocked(this) || closed <= 0) return
        val n = prefs.getInt("manual_closed", 0) + closed
        prefs.edit().putInt("manual_closed", n).apply()
        val last = prefs.getLong("last_tap_nudge", 0L)
        if (n < 3 || System.currentTimeMillis() - last < 20L * 60 * 60 * 1000) return
        prefs.edit().putInt("manual_closed", 0).putLong("last_tap_nudge", System.currentTimeMillis()).apply()
        sweepButton.postDelayed({
            if (isFinishing || busy) return@postDelayed
            AlertDialog.Builder(this)
                .setTitle(R.string.tap_nudge_title)
                .setMessage(gold(iconText(getString(R.string.tap_nudge_msg, n, n * 2), 22f)))
                .setPositiveButton(R.string.get_pro) { _, _ -> showUnlock() }
                .setNegativeButton(R.string.btn_not_now, null)
                .show()
        }, 1200)
    }

    // The closing animation: the TV's right-hand ram, or the one combined ram on phones
    private fun gaugeStart() { cleanGauge?.startCleaning() ?: ramGauge.startCleaning() }
    private fun gaugeProgress(p: Float) { cleanGauge?.setProgress(p) ?: ramGauge.setProgress(p) }
    private fun gaugeFinish() { cleanGauge?.finish() ?: ramGauge.finish() }
    private fun gaugeReset() { cleanGauge?.reset() ?: ramGauge.reset() }

    private fun startSweepUi() {
        busy = true
        sweepIsCloseAll = false
        ramBeforeSweep = sweeper.availableRam()
        beforeNowJob?.cancel()
        tvAutoButton.visibility = View.GONE
        allCleanView.animate().cancel()
        allCleanView.visibility = View.GONE
        cacheDoneJob?.cancel()
        cacheDoneView.animate().cancel()
        cacheDoneView.visibility = View.GONE
        cacheButton.visibility = View.VISIBLE
        sweepButton.visibility = View.VISIBLE
        sweepButton.isEnabled = false
        setSweepLook(Hud.GREEN, working = true)   // green while it closes (phones: the badge stops bobbing)
        sweepButton.text = if (cacheOnly) getString(R.string.progress_clearing) else getString(R.string.progress_closing)
        cacheButton.isEnabled = false
        resultText.visibility = View.GONE
        gaugeStart()
    }

    private fun endSweepUi() {
        busy = false
        sweepButton.isEnabled = true
        setSweepLook(Hud.BLUE)
        cacheButton.isEnabled = true
        updateSweepLabel()
        gaugeReset()
        tvAutoButton.visibility = if (tvGuided) View.VISIBLE else View.GONE
    }

    /** After a sweep: the result line, and memory before and now in place of the button. */
    private fun showSweepDone(result: SweepResult, failed: Int = 0) {
        endSweepUi()
        tvBackToTop()
        if (cacheOnly && pendingCacheApp != null) {
            cacheOnly = false
            val app = pendingCacheApp!!
            pendingCacheApp = null
            cacheCleared.add(app.packageName)
            val freed = if (result.cacheFreed > 0) getString(R.string.freed_amount, AppAdapter.formatBytes(result.cacheFreed)) else getString(R.string.nothing_stored)
            toast(getString(R.string.cache_cleared_tap_x, app.label, freed))
            allAppsAdapter?.notifyDataSetChanged()
            mainAdapter.notifyDataSetChanged()
            refresh()
            return
        }
        if (cacheOnly) {
            cacheOnly = false
            // the result pops in where the CLEAR CACHE button was, for 10 seconds
            val n = result.closed
            findViewById<TextView>(R.id.cacheLine1).text =
                if (n > 0) resources.getQuantityString(R.plurals.cleared_cache_of_n, n, n) else getString(R.string.cache_cleared)
            val line2 = android.text.SpannableStringBuilder()
            if (result.cacheFreed > 0) {
                val amount = AppAdapter.formatBytes(result.cacheFreed)
                line2.append(getString(R.string.freed_excl, amount))
                val at = line2.indexOf(amount).coerceAtLeast(0)
                line2.setSpan(android.text.style.RelativeSizeSpan(1.2f), at, at + amount.length, 0)
                line2.setSpan(android.text.style.ForegroundColorSpan(Hud.PURPLE), at, at + amount.length, 0)
            } else {
                line2.append(getString(R.string.nothing_stored_cap))
            }
            findViewById<TextView>(R.id.cacheLine2).text = line2
            popInPlace(cacheButton, cacheDoneView)
            cacheDoneJob = lifecycleScope.launch {
                delay(10_000)
                if (!busy) popBack(cacheButton, cacheDoneView)
            }
            refresh()
            return
        }
        Unlock.addTotals(this, result.closed, 0)
        if (!sweepIsCloseAll) maybeTapNudge(result.closed)   // closed one at a time (free: broom then ✕)
        if (sweepIsCloseAll) {
            sweepIsCloseAll = false
            if (result.closed > 0) {
                val before = ramBeforeSweep
                val closed = result.closed
                val freed = result.cacheFreed
                val time = System.currentTimeMillis()
                // read "after" once the phone has settled (Settings screens unloaded, restarts done)
                lifecycleScope.launch {
                    delay(SETTLE_MS)
                    CleanHistory.add(this@MainActivity, CleanHistory.Entry(time, closed, before, sweeper.availableRam(), freed))
                }
            }
        }
        // no text under the buttons: everything shows in place of the CLOSE ALL button
        if (failed > 0) toast(resources.getQuantityString(R.plurals.couldnt_close_n, failed, failed))
        if (result.closed == 0 && failed == 0) {
            findViewById<TextView>(R.id.beforeText).apply { visibility = View.VISIBLE; text = getString(R.string.all_clean) }
            findViewById<TextView>(R.id.nowText).text = getString(R.string.nothing_needed)
            findViewById<TextView>(R.id.cacheFreedText)?.visibility = View.GONE
            popInPlace(sweepButton, allCleanView)
            beforeNowJob = lifecycleScope.launch {
                delay(4_000)
                if (!busy) showSweepButton()
            }
        }

        if (result.closed > 0 && ramBeforeSweep > 0) {
            // Before / Now available memory pops in where the button was, for 10 seconds
            val beforeView = findViewById<TextView>(R.id.beforeText)
            val nowView = findViewById<TextView>(R.id.nowText)
            beforeView.visibility = View.VISIBLE
            beforeView.text = getString(R.string.before_available, gb1(ramBeforeSweep))
            nowView.text = ""
            val ramBefore = ramBeforeSweep
            // fill in "Now" once the phone has settled; if memory is still lower, show only "Now"
            lifecycleScope.launch {
                delay(SETTLE_MS)
                val now = sweeper.availableRam()
                if (now <= ramBefore) beforeView.visibility = View.GONE
                val nowGb = gb1(now)
                val nowLine = android.text.SpannableStringBuilder(getString(R.string.now_available, nowGb))
                val st = nowLine.indexOf(nowGb).coerceAtLeast(0)
                nowLine.setSpan(android.text.style.RelativeSizeSpan(1.2f), st, st + nowGb.length, 0)
                nowLine.setSpan(android.text.style.ForegroundColorSpan(Hud.GREEN), st, st + nowGb.length, 0)
                nowView.text = nowLine
            }
            findViewById<TextView>(R.id.cacheFreedText)?.apply {
                visibility = View.VISIBLE
                text = if (result.cacheFreed > 0) {
                    // the freed amount is a gain, so it's green like the history pop-up
                    val mb = AppAdapter.formatBytes(result.cacheFreed)
                    val line = android.text.SpannableStringBuilder(getString(R.string.cache_cleared_freed, mb))
                    val i = line.indexOf(mb)
                    if (i >= 0) line.setSpan(android.text.style.ForegroundColorSpan(Hud.GREEN), i, i + mb.length, 0)
                    line
                } else getString(R.string.cache_cleared)
            }
            popInPlace(sweepButton, allCleanView)
            beforeNowJob = lifecycleScope.launch {
                delay(10_000)
                if (!busy) showSweepButton()
            }
        }
        refresh()
    }

    /** Swaps a button for its result view, with a little pop. The button keeps its place. */
    private fun popInPlace(button: View, result: View) {
        button.visibility = View.INVISIBLE
        // the green PREVIOUS CLEAN RESULTS button hides too while the results show (Ricky)
        if (button === sweepButton) resultsTab?.visibility = View.INVISIBLE
        if (button === sweepButton) tvBackToTop()
        result.visibility = View.VISIBLE
        result.scaleX = 0.8f
        result.scaleY = 0.8f
        result.alpha = 0f
        result.animate().scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(400).setInterpolator(android.view.animation.OvershootInterpolator(1.4f)).start()
    }

    private fun popBack(button: View, result: View) {
        result.animate().alpha(0f).setDuration(250).withEndAction {
            result.visibility = View.GONE
            button.visibility = View.VISIBLE
        }.start()
    }

    private fun showSweepButton() {
        gaugeReset()
        if (allCleanView.visibility == View.VISIBLE) {
            allCleanView.animate().alpha(0f).setDuration(250).withEndAction {
                allCleanView.visibility = View.GONE
                sweepButton.visibility = View.VISIBLE
                resultsTab?.visibility = View.VISIBLE
                sweepButton.requestFocus()
                tvBackToTop()
            }.start()
        } else {
            sweepButton.visibility = View.VISIBLE
            resultsTab?.visibility = View.VISIBLE
        }
    }

    /** App Closer couldn't press the buttons on this device: show what it saw so it can be fixed. */
    private fun showReport(report: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.tweak_title)
            .setMessage(
                getString(R.string.tweak_msg) + "\n\n" + report.take(1500)
            )
            .setPositiveButton(R.string.btn_copy_report) { _, _ ->
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("App Closer report", report))
                toast(getString(R.string.report_copied))
            }
            .setNegativeButton(R.string.btn_close, null)
            .show()
    }

    // ---------- One app ----------

    private fun showOptions(app: RunningApp) {
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        if (app.isProtected) {
            actions.add(getString(R.string.remove_from_never) to { setNeverClose(app, false) })
        } else {
            actions.add(getString(R.string.never_close_it) to { setNeverClose(app, true) })
        }
        actions.add(getString(R.string.clear_its_cache) to { clearCache(app) })
        if (getSharedPreferences("auto_start", MODE_PRIVATE).getBoolean("blocked_" + app.packageName, false)) {
            actions.add(getString(R.string.stop_autostart_not_allowed) to {
                toast(getString(R.string.phone_doesnt_allow, app.label))
            })
        } else {
            actions.add(getString(R.string.stop_autostart) to { stopAutoStart(app) })
        }
        actions.add(getString(R.string.app_info) to { openAppInfo(app) })
        AlertDialog.Builder(this)
            .setTitle(if (app.isSystem) getString(R.string.app_builtin_title, app.label) else app.label)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which -> actions[which].second() }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** The ✕ on a row: closes just that app (free, unlimited). */
    // ---------- TV: Downloads (Ricky) ----------

    /** Android's own file picker, starting in Downloads, picking several files at once. */
    private val pickDownloads = registerForActivityResult(
        object : androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments() {
            override fun createIntent(context: Context, input: Array<String>): Intent =
                super.createIntent(context, input).apply {
                    if (Build.VERSION.SDK_INT >= 26) putExtra(
                        android.provider.DocumentsContract.EXTRA_INITIAL_URI,
                        android.provider.DocumentsContract.buildDocumentUri(
                            "com.android.externalstorage.documents", "primary:Download"))
                }
        }
    ) { uris -> if (uris.isNotEmpty()) confirmDeleteDownloads(uris) }

    /**
     * Since Android 11 apps can't delete other apps' files by themselves, so the person picks the
     * files in Android's file picker and App Closer deletes those (no extra permission needed).
     * Some TVs have no file picker: then it says so.
     */
    private fun openDownloads() {
        try {
            pickDownloads.launch(arrayOf("*/*"))
        } catch (_: ActivityNotFoundException) {
            AlertDialog.Builder(this)
                .setTitle(R.string.downloads_button)
                .setMessage(R.string.no_file_picker)
                .setPositiveButton(R.string.btn_ok, null)
                .show()
        }
    }

    private fun confirmDeleteDownloads(uris: List<Uri>) {
        lifecycleScope.launch {
            // names and sizes, for the "are you sure?" list
            val files = withContext(Dispatchers.IO) {
                uris.map { uri ->
                    var name = uri.lastPathSegment ?: "?"
                    var size = 0L
                    try {
                        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME,
                            android.provider.OpenableColumns.SIZE), null, null, null)?.use { c ->
                            if (c.moveToFirst()) {
                                c.getString(0)?.let { name = it }
                                if (!c.isNull(1)) size = c.getLong(1)
                            }
                        }
                    } catch (_: Exception) {
                    }
                    Triple(uri, name, size)
                }
            }
            val total = files.sumOf { it.third }
            val list = StringBuilder()
            files.take(10).forEach { list.append("\u2022 ").append(it.second).append("  (").append(AppAdapter.formatBytes(it.third)).append(")\n") }
            if (files.size > 10) list.append(getString(R.string.and_n_more, files.size - 10)).append("\n")
            AlertDialog.Builder(this@MainActivity)
                .setTitle(resources.getQuantityString(R.plurals.delete_n_files, files.size, files.size))
                .setMessage(getString(R.string.delete_files_msg, list.toString().trimEnd(), AppAdapter.formatBytes(total)))
                .setPositiveButton(R.string.btn_delete) { _, _ -> deleteDownloads(files) }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }
    }

    private fun deleteDownloads(files: List<Triple<Uri, String, Long>>) {
        lifecycleScope.launch {
            var done = 0
            var freed = 0L
            withContext(Dispatchers.IO) {
                for ((uri, _, size) in files) {
                    val ok = try {
                        android.provider.DocumentsContract.deleteDocument(contentResolver, uri)
                    } catch (_: Exception) { false }
                    if (ok) { done++; freed += size }
                }
            }
            AlertDialog.Builder(this@MainActivity)
                .setTitle(R.string.downloads_button)
                .setMessage(if (done == files.size)
                    getString(R.string.deleted_all_files, done, AppAdapter.formatBytes(freed))
                    else getString(R.string.deleted_some_files, done, files.size, AppAdapter.formatBytes(freed)))
                .setPositiveButton(R.string.btn_ok, null)
                .show()
            updateMemory()
        }
    }

    /** Free users tapped ✕ before the broom: say they must clear the cache first. */
    private fun showCacheFirst(app: RunningApp) {
        AlertDialog.Builder(this)
            .setTitle(R.string.cache_first_title)
            .setMessage(gold(iconText(getString(R.string.cache_first_msg, app.label), 22f)))
            .setPositiveButton(R.string.btn_clear_cache_now) { _, _ -> clearCache(app) }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun closeOne(app: RunningApp) {
        if (busy) return
        if (app.isProtected) {
            toast(getString(R.string.on_never_close, app.label))
            return
        }
        val svc = SweepAccessibilityService.instance
        if (svc == null) {
            if (!isTv) { showSetupIntro(); return }
            // TV without the switch: open its page so the person can press Force stop
            toast(getString(R.string.press_force_stop))
            openAppInfo(app)
            return
        }
        val pro = Unlock.isUnlocked(this)
        if (!pro && app.packageName !in cacheCleared) {
            // free: two steps per app, cache first (Ricky's free / Pro plan). A clear warning, not a
            // toast that's easy to miss, with a button that does the broom step for them.
            showCacheFirst(app)
            return
        }
        cacheCleared.remove(app.packageName)
        cacheOnly = false
        startSweepUi()
        // Pro: one tap clears the cache and closes it
        if (!svc.sweep(listOf(app.packageName to app.label), forceStop = true, clearCache = pro)) endSweepUi()
    }

    private fun clearCache(app: RunningApp) {
        if (busy) return
        val svc = SweepAccessibilityService.instance
        if (svc == null) {
            if (!isTv) { showSetupIntro(); return }
            toast(getString(R.string.select_clear_cache))
            openAppInfo(app)
            return
        }
        cacheOnly = true
        pendingCacheApp = app
        startSweepUi()
        if (!svc.sweep(listOf(app.packageName to app.label), forceStop = false, clearCache = true)) {
            cacheOnly = false
            pendingCacheApp = null
            endSweepUi()
        }
    }

    /** CLEAR CACHE: clears the cache of every launched app (Never close ones skipped). */
    private fun clearAllCaches() {
        if (busy) return
        val svc = SweepAccessibilityService.instance
        if (svc == null) {
            if (isTv) showTvAutoSteps() else showSetupIntro()
            return
        }
        if (!Unlock.canClearCache(this)) {
            showUnlock(cache = true)
            return
        }
        val targets = currentApps.filter { !it.isProtected }
        if (targets.isEmpty()) {
            toast(getString(R.string.no_apps_to_clear))
            return
        }
        cacheOnly = true
        startSweepUi()
        if (svc.sweep(targets.map { it.packageName to it.label }, forceStop = false, clearCache = true)) {
            if (!Unlock.isUnlocked(this)) {
                Unlock.useCacheClean(this)
                val left = Unlock.freeCacheCleansLeft(this)
                toast(if (left == 0) getString(R.string.last_free_cache)
                    else getString(R.string.free_cache_n, Unlock.cacheCleansUsed(this), Unlock.FREE_CACHE_CLEANS))
            }
        } else {
            cacheOnly = false
            endSweepUi()
        }
    }

    private fun setNeverClose(app: RunningApp, never: Boolean) {
        sweeper.setNeverClose(app.packageName, never)
        toast(if (never) getString(R.string.will_never_close, app.label) else getString(R.string.removed_never, app.label))
        showList(currentApps.map { if (it.packageName == app.packageName) it.copy(isProtected = never) else it })
        showNeverClose()
    }

    private fun openAppInfo(app: RunningApp) {
        openSettingsUri(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${app.packageName}")
    }

    // ---------- Guided closing (TV without the Accessibility switch) ----------

    private fun startGuided(targets: List<RunningApp>) {
        startSweepUi()
        guidedActive = true
        guidedQueue.clear()
        guidedQueue.addAll(targets)
        guidedTotal = targets.size
        guidedClosed = 0
        guidedRamBefore = sweeper.availableRam()
        sweepButton.isEnabled = true
        sweepButton.text = getString(R.string.stop_caps)
        sweepButton.setOnClickListener { finishGuided() }
        openNextGuided()
    }

    private fun openNextGuided() {
        val app = guidedQueue.removeFirstOrNull()
        if (app == null) {
            finishGuided()
            return
        }
        guidedCurrent = app
        val n = guidedTotal - guidedQueue.size
        gaugeProgress(100f * (n - 1) / guidedTotal)
        resultText.text = getString(R.string.closing_n_of, n, guidedTotal, app.label)
        resultText.visibility = View.VISIBLE
        Toast.makeText(this, getString(R.string.tv_guided_toast, app.label, n, guidedTotal), Toast.LENGTH_LONG).show()
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")))
        } catch (_: ActivityNotFoundException) {
            openNextGuided()
        }
    }

    /** Back from an app's page: count it if it was stopped, then open the next one after a moment. */
    private fun onGuidedReturn() {
        guidedCurrent?.let {
            if (sweeper.isStopped(it.packageName)) {
                guidedClosed++
                removeFromList(it.packageName)
            }
        }
        guidedCurrent = null
        val n = guidedTotal - guidedQueue.size
        gaugeProgress(100f * n / guidedTotal)
        if (guidedQueue.isEmpty()) {
            finishGuided()
            return
        }
        resultText.text = getString(R.string.next_app, guidedQueue.first().label)
        resultText.visibility = View.VISIBLE
        sweepButton.requestFocus()
        guidedNextJob?.cancel()
        guidedNextJob = lifecycleScope.launch {
            delay(1800)
            if (guidedActive) openNextGuided()
        }
    }

    private fun finishGuided() {
        if (!guidedActive) return
        guidedActive = false
        guidedNextJob?.cancel()
        guidedCurrent?.let {
            if (sweeper.isStopped(it.packageName)) {
                guidedClosed++
                removeFromList(it.packageName)
            }
        }
        guidedCurrent = null
        guidedQueue.clear()
        sweepButton.setOnClickListener { sweepAll() }
        sweepButton.isEnabled = false
        sweepButton.text = getString(R.string.finishing)
        lifecycleScope.launch {
            delay(2000)   // give Android a moment to reclaim the memory before the "after" reading
            val result = SweepResult(
                closed = guidedClosed,
                ramFreed = (sweeper.availableRam() - guidedRamBefore).coerceAtLeast(0),
                cacheFreed = 0
            )
            gaugeFinish()
            showSweepDone(result)
        }
    }

    /** TV: how to switch on automatic closing (one time). */
    /**
     * TV, before Initial Setup is done: pressing OK on anything except the ✕ (and Initial Setup itself)
     * asks for Initial Setup first, instead of starting the slow guided closing (Ricky).
     */
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val ok = event.keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER ||
            event.keyCode == android.view.KeyEvent.KEYCODE_ENTER ||
            event.keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER ||
            event.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_A
        val target = currentFocus
        if (ok && tvGuided && target != null &&
            target.id != R.id.closeX && target.id != R.id.tvAutoButton &&
            target.id != R.id.languageButton) {   // choosing a language is fine before setup
            if (event.action == android.view.KeyEvent.ACTION_UP) showSetupFirst()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun showSetupFirst() {
        AlertDialog.Builder(this)
            .setTitle(R.string.setup_needed_title)
            .setMessage(R.string.setup_needed_msg)
            .setPositiveButton(R.string.start_setup) { _, _ -> showTvAutoSteps() }
            .setNegativeButton(R.string.btn_not_now, null)
            .show()
    }

    private fun showTvAutoSteps() {
        if (closerOn) return
        // on in Settings but not running (often after an update): straight back to Accessibility (Ricky)
        if (SweepAccessibilityService.isEnabledInSettings(this)) { reopenSwitch(); return }
        // after agreeing, straight to Accessibility (Ricky: take them there automatically)
        showAccessibilityDisclosure {
            openAccessibilitySettings()
            Toast.makeText(this, getString(R.string.tv_switch_toast), Toast.LENGTH_LONG).show()
        }
    }

    private fun showTvSwitchSteps() {
        AlertDialog.Builder(this)
            .setTitle(R.string.tv_setup_title)
            .setMessage(
                getString(R.string.tv_setup_msg)
            )
            .setPositiveButton(R.string.open_accessibility) { _, _ -> openAccessibilitySettings() }
            .setNegativeButton(R.string.btn_not_now, null)
            .show()
    }

    // ---------- Help ----------

    /** Text with the app's own icons: [x] = the round red ✕, [pin] = the gold Never close pin. */
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun iconText(text: String, sizeDp: Float, textSp: Float = 16f): CharSequence {
        // returns a SpannableStringBuilder (showHelp relies on that)
        val sb = android.text.SpannableStringBuilder(text)
        val px = (sizeDp * resources.displayMetrics.density).toInt()
        // the padlock is exactly as tall as the capital letters of the text it sits in (Ricky: same height as PRO)
        val capPx = android.graphics.Paint().run {
            typeface = androidx.core.content.res.ResourcesCompat.getFont(this@MainActivity, R.font.rajdhani_semibold)
            textSize = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, textSp, resources.displayMetrics)
            val b = android.graphics.Rect()
            getTextBounds("PRO", 0, 3, b)
            b.height()
        }
        for ((token, res) in listOf("[x]" to R.drawable.ic_close_round, "[pin]" to R.drawable.ic_pin,
                "[cache]" to R.drawable.ic_cache_round,
                "[help]" to R.drawable.ic_help_round, "[exit]" to R.drawable.ic_close_round_dark,
                "[closeall]" to (if (badge != null) R.drawable.close_all_badge_mini else R.drawable.close_all_mini), "[results]" to R.drawable.results_mini, "[lock]" to R.drawable.ic_padlock,
                "[bell]" to R.drawable.ic_bell, "[history]" to R.drawable.ic_history_round, "[toggle]" to R.drawable.ic_toggle, "[lang]" to Language.iconRes(this), "[files]" to R.drawable.ic_files_round)) {
            var at = sb.indexOf(token)
            while (at >= 0) {
                val icon = if (token == "[bell]") tiltedBell()
                    else androidx.core.content.ContextCompat.getDrawable(this, res)!!
                // keep each picture's shape (the mini CLOSE ALL button is wide), a little taller if wide
                val lock = token == "[lock]"
                val h = when {
                    lock -> capPx
                    token == "[results]" -> (px * 2.0f).toInt()
                    token == "[closeall]" && badge != null -> (px * 1.6f).toInt()   // phones: the round badge
                    icon.intrinsicWidth > icon.intrinsicHeight * 2 -> (px * 1.3f).toInt()
                    else -> px
                }
                val w = if (icon.intrinsicHeight > 0) h * icon.intrinsicWidth / icon.intrinsicHeight else h
                icon.setBounds(0, 0, w, h)
                sb.replace(at, at + token.length, "\u00A0")
                sb.setSpan(android.text.style.ImageSpan(icon,
                    if (lock) android.text.style.DynamicDrawableSpan.ALIGN_BASELINE else android.text.style.DynamicDrawableSpan.ALIGN_BOTTOM),
                    at, at + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                at = sb.indexOf(token, at + 1)
            }
        }
        return sb
    }

    private fun showHelp() {
        // headings start with ## : shown bold, in the blue of the ? button (Ricky)
        val text = iconText(
            getString(R.string.help_body,
                if (Unlock.tvPlan(this)) getString(R.string.help_free_tv, Unlock.TV_FREE_CLEANS)
                else getString(R.string.help_free_days, Unlock.FREE_EVERY_DAYS),
                // phones: two toggles; TV: two buttons (chips) beside the heading
                getString(if (findViewById<View>(R.id.tvHeaderLeft) != null) R.string.help_switches_tv else R.string.help_switches_phone)), 18f
        )
        AlertDialog.Builder(this)
            .setIcon(R.drawable.ic_guide_book)
            .setTitle(R.string.help_title)
            .setMessage(headings(text))
            .setPositiveButton(R.string.btn_got_it, null)
            .show()
    }

    /** Lines starting with ## become headings: bold, in the blue of the ? button (Ricky). */
    private fun headings(cs: CharSequence): CharSequence {
        val text = cs as? android.text.SpannableStringBuilder ?: android.text.SpannableStringBuilder(cs)
        var at = text.indexOf("##")
        while (at >= 0) {
            text.delete(at, at + 2)
            val end = text.indexOf("\n", at).let { if (it < 0) text.length else it }
            text.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), at, end, 0)
            text.setSpan(android.text.style.ForegroundColorSpan(GUIDE_BLUE), at, end, 0)
            at = text.indexOf("##", end)
        }
        return gold(text)
    }

    /** {PRO} or {Pro}: the word Pro in bold gold (it always comes after the [lock] padlock, Ricky). */
    private fun gold(cs: CharSequence): CharSequence {
        val text = cs as? android.text.SpannableStringBuilder ?: android.text.SpannableStringBuilder(cs)
        var at = text.indexOf("{")
        while (at >= 0) {
            val end = text.indexOf("}", at)
            if (end < 0) break
            text.delete(end, end + 1)
            text.delete(at, at + 1)
            for (sp in text.getSpans(at, end - 1, android.text.style.ForegroundColorSpan::class.java)) {
                // a heading's blue would win otherwise: split it around the gold word
                val s0 = text.getSpanStart(sp); val e0 = text.getSpanEnd(sp); val c = sp.foregroundColor
                text.removeSpan(sp)
                if (s0 < at) text.setSpan(android.text.style.ForegroundColorSpan(c), s0, at, 0)
                if (e0 > end - 1) text.setSpan(android.text.style.ForegroundColorSpan(c), end - 1, e0, 0)
            }
            text.setSpan(android.text.style.ForegroundColorSpan(PRO_GOLD), at, end - 1, 0)
            text.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), at, end - 1, 0)
            at = text.indexOf("{", end - 1)
        }
        return text
    }

    /** PREVIOUS CLEAN RESULTS: the last 3 CLOSE ALL & CLEAN runs. */
    private fun showCleanHistory() {
        val list = CleanHistory.load(this)
        val fmt = java.text.SimpleDateFormat("EEE d MMM yyyy, HH:mm", resources.configuration.locales[0])
        val sb = android.text.SpannableStringBuilder()
        if (list.isEmpty()) sb.append(iconText(getString(R.string.no_cleans_yet), 22f))  // [closeall] = the button picture
        list.forEachIndexed { i, e ->
            if (i > 0) sb.append("\n\n")
            val st = sb.length
            sb.append(fmt.format(java.util.Date(e.time)))
            sb.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), st, sb.length, 0)
            // same light blue as the pop-up's border (bg_card stroke)
            sb.setSpan(android.text.style.ForegroundColorSpan(androidx.core.content.ContextCompat.getColor(this, R.color.neon_cyan)), st, sb.length, 0)
            // gains (apps closed, memory gained, cache freed) are green: the number and its unit
            fun appendLine(line: String, vararg green: String) {
                sb.append("\n")
                val ls = sb.length
                sb.append(line)
                var from = 0
                for (g in green) {
                    val i = line.indexOf(g, from)
                    if (i < 0) continue
                    sb.setSpan(android.text.style.ForegroundColorSpan(Hud.GREEN), ls + i, ls + i + g.length, 0)
                    from = i + g.length
                }
            }
            appendLine(resources.getQuantityString(R.plurals.apps_closed_n, e.closed, e.closed), e.closed.toString())
            if (e.before > 0) {
                if (e.after > e.before) {
                    val b = gb1(e.before); val a = gb1(e.after)
                    val line = getString(R.string.memory_before_after, b, a)
                    // green only the "after" figure: search past the "before" one
                    sb.append("\n"); val ls = sb.length; sb.append(line)
                    val i = line.indexOf(a, line.indexOf(b) + b.length)
                    if (i >= 0) sb.setSpan(android.text.style.ForegroundColorSpan(Hud.GREEN), ls + i, ls + i + a.length, 0)
                } else appendLine(getString(R.string.memory_after_only, gb1(e.after)))
            }
            if (e.cacheFreed > 0) {
                val mb = AppAdapter.formatBytes(e.cacheFreed)
                appendLine(getString(R.string.cache_cleared_line, getString(R.string.freed_amount, mb)), mb)
            } else appendLine(getString(R.string.cache_cleared_line, getString(R.string.nothing_stored)))
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.history_title)
            .setMessage(sb)
            .setPositiveButton(R.string.btn_ok, null)
            .show()
    }

    /** "Annoyed by auto-starting apps?": tips done in the phone's own settings, with shortcuts there. */
    private fun showAutoStartTips() {
        val tips = headings(iconText(
            getString(R.string.autostart_tips) + getString(R.string.autostart_tips_pro) + getString(R.string.autostart_tips_end), 18f
        ))
        // bottom row, in Ricky's order: Go to » Apps · Battery settings · Close
        val d = resources.displayMetrics.density
        lateinit var dialog: AlertDialog
        // same font and size as the tips text above (Ricky); Apps and Battery settings get a border
        val font = androidx.core.content.res.ResourcesCompat.getFont(this, R.font.rajdhani_semibold)
        fun link(t: String, color: Int, boxed: Boolean, action: () -> Unit) = TextView(this).apply {
            text = t
            textSize = 16f
            maxLines = 1
            typeface = font
            setTextColor(color)
            gravity = android.view.Gravity.CENTER
            setPadding((10 * d).toInt(), (6 * d).toInt(), (10 * d).toInt(), (6 * d).toInt())
            if (boxed) background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 8 * d
                setStroke((1.5f * d).toInt().coerceAtLeast(2), 0xFF35D7FF.toInt())
                setColor(0x1A35D7FF)
            }
            val a = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
            foreground = a.getDrawable(0); a.recycle()
            setOnClickListener { dialog.dismiss(); action() }
        }
        fun gap() = View(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding((22 * d).toInt(), (4 * d).toInt(), (14 * d).toInt(), (14 * d).toInt())
            addView(TextView(this@MainActivity).apply {
                text = getString(R.string.go_to)
                textSize = 16f
                typeface = font
                maxLines = 1
                setTextColor(getColor(R.color.text_dim))
                setPadding(0, 0, (8 * d).toInt(), 0)
            })
            addView(link(getString(R.string.apps), 0xFF8FD0FF.toInt(), true) {
                try {
                    startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))
                } catch (_: Exception) {
                    toast(getString(R.string.open_settings_apps))
                }
            })
            addView(gap())
            addView(link(getString(R.string.battery_settings), 0xFF8FD0FF.toInt(), true) { openBatterySettings() })
            addView(gap())
            addView(link(getString(R.string.btn_close), getColor(R.color.text_dim), false) { })
        }
        dialog = AlertDialog.Builder(this)
            .setTitle(R.string.autostart_title)
            .setMessage(tips)
            .setView(row)
            .create()
        dialog.show()
    }

    private fun openBatterySettings() {
        for (i in listOf(Intent(Intent.ACTION_POWER_USAGE_SUMMARY), Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), Intent(Settings.ACTION_SETTINGS))) {
            try {
                startActivity(i)
                return
            } catch (_: Exception) {
            }
        }
    }

    // ---------- Settings screens ----------

    /**
     * The real Accessibility screen inside the device's own Settings app. Needed on some TVs and
     * projectors where the standard "open Accessibility" request goes nowhere.
     */
    private fun findAccessibilityScreen(): Intent? {
        val pkgs = linkedSetOf("com.android.tv.settings", "com.google.android.tv.settings", "com.android.settings")
        packageManager.resolveActivity(Intent(Settings.ACTION_SETTINGS), 0)?.activityInfo?.packageName?.let { pkgs.add(it) }
        val found = ArrayList<android.content.pm.ActivityInfo>()
        for (pkg in pkgs) {
            val acts = try {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES).activities
            } catch (_: Exception) {
                null
            } ?: continue
            acts.filterTo(found) { it.exported && it.enabled && it.name.contains("ccessibility") }
        }
        val best = found.firstOrNull { it.name.endsWith("AccessibilityActivity") || it.name.endsWith("AccessibilitySettingsActivity") }
            ?: found.firstOrNull { it.name.endsWith("ccessibilitySettings") }
            ?: found.firstOrNull()
        return best?.let { Intent().setClassName(it.packageName, it.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    }

    /**
     * Test copies from before the Play Store ID changed are a separate app, also called App Closer.
     * Accessibility then lists two "App Closer"s and the switch often gets turned on for the old one,
     * so setup goes round in circles. Spot it and get it uninstalled first.
     */
    private fun oldVersionInstalled(): Boolean = try {
        packageManager.getPackageInfo(OLD_PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    private fun showRemoveOldVersion() {
        AlertDialog.Builder(this)
            .setTitle(R.string.old_version_title)
            .setMessage(R.string.old_version_msg)
            .setPositiveButton(R.string.old_version_button) { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$OLD_PACKAGE")))
                } catch (_: Exception) {
                    openSettingsUri(Settings.ACTION_SETTINGS, null)
                }
            }
            .setNegativeButton(R.string.btn_not_now, null)
            .show()
    }

    private fun openAccessibilitySettings() {
        if (oldVersionInstalled()) {
            showRemoveOldVersion()
            return
        }
        val standard = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        val direct = findAccessibilityScreen()
        // TVs: go straight to the real screen first. Phones: the standard request works fine.
        val order = if (isTv) listOfNotNull(direct, standard) else listOfNotNull(standard, direct)
        for (intent in order) {
            val target = packageManager.resolveActivity(intent, 0)?.activityInfo ?: continue
            if (!target.exported || !target.enabled || target.packageName == "android") continue
            try {
                startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
        openSettingsUri(Settings.ACTION_SETTINGS, null)
        toast(getString(if (isTv) R.string.select_accessibility_tv else R.string.tap_accessibility))
    }

    private fun openSettingsUri(action: String, uri: String?) {
        try {
            val i = Intent(action)
            if (uri != null) i.data = Uri.parse(uri)
            startActivity(i)
        } catch (_: ActivityNotFoundException) {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        }
    }

    // ---------- Pro ----------

    private fun titleTapped() {
        // Copies not from the Play Store: tap the title 7 times to lock / unlock and try the paywall
        val now = System.currentTimeMillis()
        if (now - titleTapStart > 4000) { titleTapStart = now; titleTaps = 0 }
        if (++titleTaps >= 7) {
            titleTaps = 0
            when (Unlock.toggleOwnerUnlock(this)) {
                true -> toast(getString(R.string.unlocked_test))
                false -> toast(getString(R.string.locked_test))
                null -> Unit
            }
            updateSweepLabel()
        }
    }

    /** Counts one free Close All clean and says how many are left. */
    private fun countFreeClean() {
        if (Unlock.isUnlocked(this)) return
        Unlock.useClean(this)
        toast(freeCleanNote())
    }

    /** After a free Close All, or on the Pro screen: when the next free one is ready (TV: how many are left). */
    private fun freeCleanNote(): String = when {
        !Unlock.tvPlan(this) -> getString(R.string.next_free_clean_on, nextFreeDay())
        Unlock.tvFreeCleansLeft(this) > 0 -> getString(R.string.free_closeall_left, Unlock.tvFreeCleansLeft(this))
        else -> getString(R.string.free_closeall_used_up, Unlock.TV_FREE_CLEANS)
    }

    /** The day and time the next free Close All is ready, e.g. "Sun 13 Dec, 21:32". */
    private fun nextFreeDay(): String =
        java.text.SimpleDateFormat("EEE d MMM, HH:mm", resources.configuration.locales[0])
            .format(java.util.Date(Unlock.nextFreeCleanAt(this)))

    /** The App Closer Pro screen: their own results, what's included, one button. */
    /**
     * Pro: App Closer sets the app's Battery to Restricted for you (Android's own setting, which stops
     * it running in the background). Free: shows how to do it yourself, with Get Pro as the shortcut.
     */
    private fun stopAutoStart(app: RunningApp) {
        if (busy) return
        val svc = SweepAccessibilityService.instance
        if (!Unlock.isUnlocked(this) || svc == null) {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.stop_x_autostart, app.label))
                .setMessage(gold(iconText(
                    (if (svc == null) "" else getString(R.string.manual_pro_line)) +
                        getString(R.string.manual_steps, app.label), 16f
                )))
                .setPositiveButton(R.string.open_app_info) { _, _ -> openAppInfo(app) }
                .apply { if (svc != null) setNeutralButton(R.string.get_pro) { _, _ -> showUnlock(reason = getString(R.string.stop_autostart_is_pro)) } }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.stop_x_autostart_q, app.label))
            .setMessage(getString(R.string.confirm_restrict_msg, app.label))
            .setPositiveButton(R.string.stop_it) { _, _ ->
                busy = true
                val started = svc.restrictBackground(app.packageName, app.label) { result, report ->
                    busy = false
                    when (result) {
                        SweepAccessibilityService.Restrict.DONE ->
                            toast(getString(R.string.set_restricted, app.label))
                        SweepAccessibilityService.Restrict.BLOCKED -> {
                            // remember it, so the option shows as not available next time
                            getSharedPreferences("auto_start", MODE_PRIVATE).edit()
                                .putBoolean("blocked_" + app.packageName, true).apply()
                            AlertDialog.Builder(this)
                                .setTitle(getString(R.string.not_allowed_title, app.label))
                                .setMessage(getString(R.string.not_allowed_msg, app.label))
                                .setPositiveButton(R.string.btn_ok, null)
                                .show()
                        }
                        SweepAccessibilityService.Restrict.FAILED -> AlertDialog.Builder(this)
                            .setTitle(R.string.couldnt_finish_title)
                            .setMessage(getString(R.string.couldnt_finish_msg, app.label))
                            .setPositiveButton(R.string.open_app_info) { _, _ -> openAppInfo(app) }
                            .setNeutralButton(R.string.btn_copy_report) { _, _ ->
                                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                cm.setPrimaryClip(android.content.ClipData.newPlainText("App Closer report", report))
                                toast(getString(R.string.report_copied))
                            }
                            .setNegativeButton(R.string.btn_close, null)
                            .show()
                    }
                }
                if (!started) busy = false
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showUnlock(cache: Boolean = false, reason: String? = null) {
        if (unlockDialog?.isShowing == true) return
        val view = layoutInflater.inflate(R.layout.dialog_unlock, null)
        val stats = view.findViewById<TextView>(R.id.unlockStats)
        val buy = view.findViewById<Button>(R.id.unlockBuy)
        // the gold padlock goes wherever Pro is mentioned (Ricky)
        view.findViewById<TextView>(R.id.unlockTitle).text = gold(iconText("APP CLOSER [lock]\u00A0{PRO}", 22f, textSp = 20f))
        androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_padlock)?.let { lock ->
            val h = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, 17 * 0.7f, resources.displayMetrics).toInt()
            lock.setBounds(0, 0, h * lock.intrinsicWidth / lock.intrinsicHeight.coerceAtLeast(1), h)
            buy.setCompoundDrawablesRelative(lock, null, null, null)
            buy.compoundDrawablePadding = (8 * resources.displayMetrics.density).toInt()
            buy.setPadding((24 * resources.displayMetrics.density).toInt(), 0, (24 * resources.displayMetrics.density).toInt(), 0)
        }
        val closed = Unlock.totalClosed(this)
        val used = reason ?: if (cache) getString(R.string.used_free_cache, Unlock.FREE_CACHE_CLEANS)
            else freeCleanNote()
        stats.text = if (closed > 0) {
            run {
                val n = resources.getQuantityString(R.plurals.apps_n, closed, closed)
                val line = getString(R.string.closed_with, n)
                val at = line.indexOf(n).coerceAtLeast(0)
                colored(line.substring(0, at), 0, n, Hud.RED, line.substring(at + n.length) + "\n" + used, 0)
            }
        } else {
            used
        }
        val launch = view.findViewById<TextView>(R.id.unlockLaunch)
        fun setPrice() {
            buy.text = Unlock.price()?.let { getString(R.string.get_pro_for, it) } ?: getString(R.string.get_pro_oneoff)
            // a launch discount set in Play Console: "LAUNCH PRICE · normally £3.99" with the old price struck out
            val full = Unlock.fullPrice()
            launch?.visibility = if (full != null) View.VISIBLE else View.GONE
            if (full != null && launch != null) {
                val line = android.text.SpannableStringBuilder(getString(R.string.launch_price_normally, full))
                val i = line.indexOf(full)
                if (i >= 0) line.setSpan(android.text.style.StrikethroughSpan(), i, i + full.length, 0)
                launch.text = line
            }
        }
        setPrice()
        Unlock.connect(this) { if (unlockDialog?.isShowing == true) setPrice() }
        val dialog = AlertDialog.Builder(this).setView(view).create()
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        buy.setOnClickListener { Unlock.buy(this)?.let { toast(it) } }
        view.findViewById<Button>(R.id.unlockLater).setOnClickListener { dialog.dismiss() }
        view.findViewById<Button>(R.id.unlockRestore).setOnClickListener {
            toast(getString(R.string.checking_play))
            Unlock.connect(this) {
                if (!Unlock.isUnlocked(this)) toast(getString(R.string.no_purchase))
            }
        }
        unlockDialog = dialog
        dialog.show()
        buy.requestFocus()
    }

    // ---------- Look ----------

    /** The sci-fi HUD look: cut-corner neon panels and buttons. */
    private fun applyHudTheme() {
        val look = Themes.load(this)
        val d = resources.displayMetrics.density
        findViewById<View>(R.id.mainScroll)?.setBackgroundResource(look.background)
        appsCountText.setTextColor(0xFFE6F7FF.toInt())
        // no border around launched apps: just the folder rows on the app background (Ricky)
        findViewById<View>(R.id.listPanel)?.background = null
        findViewById<View>(R.id.switchPanel)?.background = null
        // green PREVIOUS CLEAN RESULTS tab: its bottom hides behind the CLOSE ALL & CLEAN button
        findViewById<View>(R.id.resultsTab)?.background =
            HudDrawable(d, Hud.GREEN, 0xFF0E3524.toInt(), 0xFF081E14.toInt(), cut = 12f, glow = false, accents = true)   // floats on the app background (Ricky)
        // the ram, User guide and the switches float on the background with no boxes (Ricky's ask)
        findViewById<View>(R.id.ramPanel)?.background = null
        ramFreeText.background = HudDrawable(d, Hud.GREEN, 0xFF0B2A1C.toInt(), 0xFF081E14.toInt(), cut = 7f, glow = false, accents = false)
        // phones, tidy look (Ricky, 11 Dec): the RAM figures sit in one rounded card, GB AVAILABLE in a green pill
        if (findViewById<View>(R.id.ramBar) != null) {
            findViewById<View>(R.id.ramPanel)?.background = tidyCard(12f)
            ramFreeText.background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 6 * d
                setColor(0xFF14402A.toInt())
                setStroke((1.5f * d).toInt(), 0xFF2ECC71.toInt())
            }
        }
        findViewById<View>(R.id.helpButton)?.background =
            HudDrawable(d, look.edge, 0xFF0B1A28.toInt(), 0xFF081320.toInt(), cut = 7f, glow = false, accents = false)
        setSweepLook(Hud.BLUE)
        cacheButton.background = Hud.button(this, Hud.PURPLE)
        // TV remote: the same glowing fire-orange outline on everything it can select (Ricky)
        for (id in intArrayOf(R.id.neverLink, R.id.autoStartLink))
            findViewById<View>(id)?.foreground = FireFocusDrawable(d)
        // switches: a rounded (pill) outline that goes right round the words and the toggle (Ricky)
        for (id in intArrayOf(R.id.switchYourApps, R.id.switchBuiltIn))
            findViewById<View>(id)?.foreground = FireFocusDrawable(d, pill = true)
        // round buttons: a round fire outline (the TV remote's focus)
        for (id in intArrayOf(R.id.closeX, R.id.guideButton, R.id.historyButton, R.id.languageButton, R.id.downloadsButton))
            findViewById<View>(id)?.foreground = FireFocusDrawable(d, round = true)
        if (isTv && badge != null) sweepButton.foreground = FireFocusDrawable(d, round = badgePill == 0)
        for (id in intArrayOf(R.id.tvAutoButton)) {
            findViewById<View>(id)?.background = Hud.button(this, Hud.CYAN)
        }
        updateSweepLabel()
    }

    // ---------- Helpers ----------

    private fun updateMemory() {
        val info = sweeper.memoryInfo()
        if (info.totalMem <= 0) return
        val used = info.totalMem - info.availMem
        ramGauge.setPercent(used * 100f / info.totalMem)
        val bar = findViewById<android.widget.ProgressBar>(R.id.ramBar)
        if (bar != null) {
            // phones, tidy look: used in white, total in cyan, and a bar showing how full it is
            bar.progress = (used * 1000 / info.totalMem).toInt()
            ramUsedText.text = colored(gb(used), 0, " / " + gb(info.totalMem), Hud.CYAN)
        } else {
            ramUsedText.text = colored(gb(used), Hud.RED, " / ", 0xFF5C7F99.toInt(), gb(info.totalMem), Hud.GREEN)
        }
        ramFreeText.text = getString(R.string.gb_available, gb(info.availMem))
    }

    /** 2.8 GB style */
    private fun gb1(bytes: Long): String = String.format(java.util.Locale.UK, "%.1f GB", bytes / 1024.0 / 1024.0 / 1024.0)

    /** 4.25 GB style */
    private fun gb(bytes: Long): String {
        val v = bytes / 1024.0 / 1024.0 / 1024.0
        return String.format("%.2f", v).trimEnd('0').trimEnd('.') + " GB"
    }

    /** Keeps [v] on one line, shrinking its text (down to 10sp) when a translation is too long. */
    private fun fitOneLine(v: TextView) {
        val maxSp = (v.textSize / resources.displayMetrics.scaledDensity).toInt().coerceAtLeast(11)
        v.maxLines = 1
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            v, 10, maxSp, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
    }

    /**
     * Tidy look (Ricky, 11 Dec, phone and TV): "Launched Apps [N]" on the left and two chips on the
     * right, "Built-In Apps" and "My Apps". Each chip is lit when its list is shown; tapping it flips
     * the (hidden) switch behind it, so the rule "at least one on" still holds.
     */
    private fun switchesIntoListHeader() {
        // Ricky (11 Dec): phones keep the previous look, the toggle row under the heading
        if (findViewById<View>(R.id.tvHeaderLeft) == null) { switchesRowPhone(); return }
        val headerRow = listHeader.parent as? LinearLayout ?: return
        val panel = findViewById<LinearLayout>(R.id.switchPanel) ?: return
        findViewById<View>(R.id.neverLink)?.visibility = View.GONE
        findViewById<View>(R.id.builtInLabel)?.visibility = View.GONE
        val wide = findViewById<View>(R.id.tvHeaderLeft) != null
        val headSp = if (wide) 26f else 20f
        // the heading shrinks to fit (autosize), so its largest size is what changes
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            listHeader, 10, headSp.toInt(), 1, android.util.TypedValue.COMPLEX_UNIT_SP)
        val d = resources.displayMetrics.density
        val chipSp = if (wide) 20f else 14f
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = tidyCard(10f)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        fun chip(textRes: Int, sw: SwitchCompat) = TextView(this).apply {
            text = getString(textRes)
            typeface = listHeader.typeface
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, chipSp)
            maxLines = 1
            gravity = android.view.Gravity.CENTER
            setPadding(dp(12), dp(5), dp(12), dp(5))
            isClickable = true
            isFocusable = true
            if (wide) foreground = FireFocusDrawable(d, pill = true)
            setOnClickListener { sw.toggle(); paintChips() }
        }
        val a = chip(R.string.built_in_apps, switchBuiltIn)
        val b = chip(R.string.my_apps, switchYourApps)
        builtInChip = a; myAppsChip = b
        bar.addView(a)
        bar.addView(b, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(4) })
        headerRow.addView(bar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(8) })
        panel.visibility = View.GONE
        paintChips()
        // TV / tablet (Ricky, 17 Dec): the search bar under the heading, with Pinned Apps [ n ] beside it
        val box = headerRow.parent as? LinearLayout ?: return
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        box.addView(searchRow, box.indexOfChild(headerRow) + 1, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10); bottomMargin = dp(4) })
        addSearchBar(searchRow, 0, tv = true)
        findViewById<TextView>(R.id.neverLink)?.let { link ->
            (link.parent as? android.view.ViewGroup)?.removeView(link)
            link.visibility = View.VISIBLE
            link.typeface = listHeader.typeface
            link.letterSpacing = 0.06f
            link.setTextColor(listHeader.currentTextColor)
            link.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22f)
            link.maxLines = 1
            link.gravity = Gravity.CENTER
            link.background = tidyCard(10f)
            link.setPadding(dp(22), dp(10), dp(22), dp(10))
            searchRow.addView(link, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = dp(14) })
        }
    }

    /**
     * Phones (the look Ricky kept, 10 Dec): the switches get their own row under the Launched Apps
     * heading, the same size as the heading: "Built-In Apps [toggle] [toggle] My Apps".
     */
    private fun switchesRowPhone() {
        val headerRow = listHeader.parent as? LinearLayout ?: return
        val box = headerRow.parent as? LinearLayout ?: return
        val panel = findViewById<LinearLayout>(R.id.switchPanel) ?: return
        val builtInLabel = findViewById<TextView>(R.id.builtInLabel) ?: return
        val wideScreen = findViewById<View>(R.id.tvHeaderLeft) != null
        // phones: "Pinned Apps [ n ]" on the right of the Launched Apps heading opens the pinned list (Ricky)
        findViewById<TextView>(R.id.neverLink)?.let { link ->
            if (wideScreen) { link.visibility = View.GONE; return@let }
            link.visibility = View.VISIBLE
            link.typeface = listHeader.typeface
            link.letterSpacing = 0.06f
            link.setTextColor(listHeader.currentTextColor)
            link.maxLines = 1
            link.setPadding(dp(8), dp(4), 0, dp(4))
            androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                link, 10, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            link.layoutParams = (link.layoutParams as LinearLayout.LayoutParams).apply { width = 0; weight = 0.85f }
            link.gravity = android.view.Gravity.END or android.view.Gravity.CENTER_VERTICAL
        }
        val myAppsLabel = TextView(this).apply {
            setOnClickListener { switchYourApps.toggle() }
        }
        // TV / tablet: bigger words and toggles, easier to read across the room (Ricky)
        val wide = findViewById<View>(R.id.tvHeaderLeft) != null
        val headSp = if (wide) 26f else 18f
        // the heading shrinks to fit (autosize), so its largest size is what changes
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            listHeader, 10, headSp.toInt(), 1, android.util.TypedValue.COMPLEX_UNIT_SP)
        builtInLabel.text = getString(R.string.built_in_apps)
        myAppsLabel.text = getString(R.string.my_apps)
        switchYourApps.text = ""
        switchBuiltIn.text = ""
        for (label in listOf(builtInLabel, myAppsLabel)) {
            label.typeface = listHeader.typeface
            label.letterSpacing = 0.06f
            label.setTextColor(listHeader.currentTextColor)
            label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, headSp)   // the heading's size
            label.maxLines = 1
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        for (v in listOf(builtInLabel, switchBuiltIn, switchYourApps)) panel.removeView(v)
        fun lp(start: Int) = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = start; gravity = android.view.Gravity.CENTER_VERTICAL }
        // toggles drawn 1.5x on TV; the extra margins make room for the scaled size
        val tog = if (wide) 1.5f else 1f
        val m = if (wide) dp(16) else 0
        for (sw in listOf(switchBuiltIn, switchYourApps)) { sw.scaleX = tog; sw.scaleY = tog }
        row.addView(builtInLabel, lp(0))
        row.addView(switchBuiltIn, lp(dp(8) + m))
        row.addView(switchYourApps, lp(dp(4) + 2 * m))
        row.addView(myAppsLabel, lp(dp(8) + m))
        switchYourApps.switchPadding = 0
        switchBuiltIn.switchPadding = 0
        box.addView(row, box.indexOfChild(headerRow) + 1, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(4); bottomMargin = dp(2) })
        panel.visibility = View.GONE
        if (!wideScreen) addSearchBar(box, box.indexOfChild(row) + 1)
    }

    private var searchBox: EditText? = null
    /** The words typed in the search bar, split at commas ("chrome, maps" finds both). */
    private var searchTerms: List<String> = emptyList()

    /**
     * Phones (Ricky, 17 Dec): a quick search bar under the Built-In Apps / My Apps row. The app
     * folders move down to make room. Commas (with or without a space) search for several apps.
     */
    private fun addSearchBar(box: LinearLayout, at: Int, tv: Boolean = false) {
        val d = resources.displayMetrics.density
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 22 * d
                setColor(0xFF0E1C2B.toInt())
                setStroke((1.5f * d).toInt(), Hud.CYAN)
            }
            setPadding(dp(14), 0, dp(6), 0)
        }
        bar.addView(ImageView(this).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            imageTintList = android.content.res.ColorStateList.valueOf(Hud.CYAN)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(if (tv) 28 else 22), dp(if (tv) 28 else 22)))
        val clear = ImageView(this).apply {
            setImageResource(R.drawable.ic_close_round)
            contentDescription = getString(R.string.search_clear)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            visibility = View.GONE
        }
        val edit = EditText(this).apply {
            hint = getString(R.string.search_apps_hint)
            setHintTextColor(getColor(R.color.text_dim))
            setTextColor(getColor(R.color.text_main))
            typeface = listHeader.typeface
            textSize = if (tv) 22f else 16f
            background = null
            // TV remote: the bar's edge turns the focus pink while the search bar is selected
            if (tv) setOnFocusChangeListener { _, has ->
                (bar.background as? android.graphics.drawable.GradientDrawable)
                    ?.setStroke(((if (has) 3f else 1.5f) * d).toInt(), if (has) Hud.FOCUS else Hud.CYAN)
            }
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setSingleLine(true)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
            setPadding(dp(10), 0, dp(4), 0)
            setOnEditorActionListener { v, _, _ -> hideKeyboard(v); true }
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) {
                    searchTerms = (s ?: "").split(',').map { it.trim() }.filter { it.isNotEmpty() }
                    clear.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                    showList(currentApps)
                }
            })
        }
        clear.setOnClickListener { edit.setText(""); hideKeyboard(edit) }
        bar.addView(edit, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        bar.addView(clear, LinearLayout.LayoutParams(dp(36), dp(36)))
        if (tv) {
            box.addView(bar, at, LinearLayout.LayoutParams(0, dp(58), 1f))
            clear.isFocusable = true
            clear.foreground = FireFocusDrawable(d, round = true)
        } else {
            box.addView(bar, at, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(44)).apply {
                topMargin = dp(6); bottomMargin = dp(2)
            })
        }
        searchBox = edit
        searchOnTv = tv
        // phones: don't pop the keyboard up when the screen opens: the bar only takes focus when tapped
        // (TV starts on the big button, so nothing is needed there)
        if (!tv) findViewById<View>(R.id.mainScroll).apply { isFocusableInTouchMode = true; requestFocus() }
    }

    private var searchOnTv = false

    /**
     * While the keyboard is up for the search bar, the title, memory figures and big button step
     * aside so the matching apps show between the search bar and the keyboard. They come back
     * as soon as the keyboard goes away.
     */
    private fun searchMode(keyboard: Boolean) {
        val box = searchBox ?: return
        val on = keyboard && box.hasFocus()
        val header = findViewById<View>(R.id.appTitle)?.parent as? View
        val button = sweepButton.parent as? View
        for (v in listOf(header, button)) v?.visibility = if (on) View.GONE else View.VISIBLE
        if (!keyboard && box.hasFocus() && !searchOnTv) { box.clearFocus(); findViewById<View>(R.id.mainScroll).requestFocus() }
    }

    private fun hideKeyboard(v: View) {
        (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager)
            .hideSoftInputFromWindow(v.windowToken, 0)
        if (searchOnTv) return   // TV: the remote stays on the search bar, ready to move down to the apps
        v.clearFocus()
        findViewById<View>(R.id.mainScroll).requestFocus()
    }

    private var builtInChip: TextView? = null
    private var myAppsChip: TextView? = null

    /** Lights each chip whose list is shown (filled, cyan edge, white words); the other is dim. */
    private fun paintChips() {
        val d = resources.displayMetrics.density
        for ((chip, sw) in listOf(builtInChip to switchBuiltIn, myAppsChip to switchYourApps)) {
            if (chip == null) continue
            val on = sw.isChecked
            chip.background = if (on) android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 8 * d
                setColor(0xFF1E466E.toInt())
                setStroke((1.5f * d).toInt(), Hud.CYAN)
            } else null
            chip.setTextColor(if (on) 0xFFFFFFFF.toInt() else 0xFF8296AA.toInt())
            chip.isSelected = on
        }
    }

    /** The tidy look's card: dark slate, rounded, with a thin blue-grey edge (Ricky, 11 Dec). */
    private fun tidyCard(radiusDp: Float) = android.graphics.drawable.GradientDrawable().apply {
        val d = resources.displayMetrics.density
        cornerRadius = radiusDp * d
        setColor(0xE60E1A28.toInt())
        setStroke(maxOf(1, (1f * d).toInt()), 0xFF3C6E8C.toInt())
    }

    /** Phones: Ricky's round APP CLOSER badge (bobbing, glowing red button) is Close All & Clean. */
    private var badge: CloseAllBadgeDrawable? = null

    private var badgeSize = 0
    private var badgePill = 0

    private fun useBadgeButton() {
        val size = dp(140)
        badgeSize = size
        val b = CloseAllBadgeDrawable(this)
        badge = b
        sweepButton.apply {
            (layoutParams as FrameLayout.LayoutParams).apply {
                width = size; height = size; topMargin = 0
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }
            minHeight = 0; minimumHeight = 0
            setPadding(0, 0, 0, 0)
            background = b
            // the words stay for TalkBack, but the badge says it all on screen
            setTextColor(android.graphics.Color.TRANSPARENT)
            setShadowLayer(0f, 0f, 0f, 0)
            contentDescription = getString(R.string.close_all_clean)
        }
        // the before / now results pop in where the badge was, taking the same space
        (allCleanView.layoutParams as FrameLayout.LayoutParams).topMargin = 0
        allCleanView.minimumHeight = size
        // Ricky: the same space below the button as between the title and the top of the button.
        // Measured once the screen is laid out, then the gap under the button is grown to match.
        val title = findViewById<View>(R.id.appTitle)
        val holder = sweepButton.parent as View
        sweepButton.viewTreeObserver.addOnGlobalLayoutListener(object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (title == null || sweepButton.height == 0 || listHeader.height == 0) return
                sweepButton.viewTreeObserver.removeOnGlobalLayoutListener(this)
                val a = IntArray(2)
                title.getLocationInWindow(a); val titleBottom = a[1] + title.height
                sweepButton.getLocationInWindow(a); val buttonTop = a[1]; val buttonBottom = a[1] + sweepButton.height
                listHeader.getLocationInWindow(a); val headingTop = a[1]
                // a little more room under the round button (Ricky)
                val wide = findViewById<View>(R.id.tvHeaderLeft) != null
                val extra = if (wide) dp(28) else dp(30)   // TV: matching the gap above was far too big (Ricky)
                badgeGap = (holder.layoutParams as android.view.ViewGroup.MarginLayoutParams).bottomMargin + extra
                applyBadgeGap()
            }
        })
    }

    /** The gap under the badge; while the countdown pill shows under it, the gap shrinks by the pill. */
    private var badgeGap = -1
    private fun applyBadgeGap() {
        if (badgeGap < 0) return
        val holder = sweepButton.parent as View
        holder.layoutParams = (holder.layoutParams as android.view.ViewGroup.MarginLayoutParams).apply {
            bottomMargin = (badgeGap - badgePill).coerceAtLeast(dp(4))
        }
    }

    /** Ricky's bell, tilted slightly the other way (Ricky: top leans away from the words). */
    private fun tiltedBell(): android.graphics.drawable.Drawable {
        val src = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.ic_bell)
        val n = maxOf(src.width, src.height)
        val out = android.graphics.Bitmap.createBitmap(n, n, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(out).apply {
            rotate(-22f, n / 2f, n / 2f)
            scale(0.9f, 0.9f, n / 2f, n / 2f)
            drawBitmap(src, (n - src.width) / 2f, (n - src.height) / 2f,
                android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG))
        }
        return android.graphics.drawable.BitmapDrawable(resources, out)
    }

    /** The Close All button's look: the badge on phones (still while it works), a coloured HUD button on TV. */
    private fun setSweepLook(color: Int, working: Boolean = false) {
        val b = badge
        if (b != null) {
            sweepButton.background = b
            b.setBobbing(!working && b.lockedLabel == null)
        } else {
            sweepButton.background = Hud.button(this, color)
        }
    }

    /** The green tab behind Close All, only on TV: phones use the graph button instead. */
    private val resultsTab: View?
        get() = if (findViewById<View>(R.id.historyButton) != null) null else findViewById(R.id.resultsTab)

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

/** Builds text where some parts are coloured: colored("4.97 GB", RED, " / 7.26 GB"). Colour 0 = white. */
private fun colored(vararg parts: Any): CharSequence {
    val sb = android.text.SpannableStringBuilder()
    var i = 0
    while (i < parts.size) {
        val text = parts[i].toString()
        val color = if (i + 1 < parts.size && parts[i + 1] is Int) parts[i + 1] as Int else 0
        val start = sb.length
        sb.append(text)
        if (color != 0) {
            sb.setSpan(android.text.style.ForegroundColorSpan(color), start, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        i += if (i + 1 < parts.size && parts[i + 1] is Int) 2 else 1
    }
    return sb
}
