package com.rickyboy.appsweep

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One press, no menus: Close All on every launched app (Never close ones skipped), then home.
 * Launched from the "Quick Close" tile on the TV home screen, the phone icon shortcut,
 * or the Quick Settings tile.
 */
class QuickSweepActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quick)
        val status = findViewById<TextView>(R.id.quickStatus)
        val result = findViewById<TextView>(R.id.quickResult)
        val openButton = findViewById<Button>(R.id.quickOpen)
        openButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // The Quick Close tile and the icon shortcut are Pro only (Ricky): free users get the Pro screen
        if (!Unlock.isUnlocked(this)) {
            startActivity(Intent(this, MainActivity::class.java).putExtra("show_unlock", true)
                .putExtra("unlock_reason", getString(R.string.quick_close_pro_only)))
            finishAndRemoveTask()
            return
        }
        val svc = SweepAccessibilityService.instance
        if (svc == null) {
            // Not set up yet (or a TV using guided closing): the main screen takes over
            startActivity(Intent(this, MainActivity::class.java).putExtra("auto_sweep", true))
            finishAndRemoveTask()
            return
        }
        lifecycleScope.launch {
            val sweeper = Sweeper(applicationContext)
            val targets = withContext(Dispatchers.IO) { sweeper.launchedApps() }
                .filter { !it.isProtected }
                .map { it.packageName to it.label }
            if (targets.isEmpty()) {
                status.text = getString(R.string.all_clean_check)
                result.text = getString(R.string.no_apps_to_close_short)
                result.visibility = View.VISIBLE
                openButton.visibility = View.GONE
                delay(2500)
                finishAndRemoveTask()
                return@launch
            }
            if (svc.sweep(targets, finish = SweepAccessibilityService.Finish.GO_HOME)) {
                Unlock.useClean(applicationContext)
            }
            finishAndRemoveTask()
        }
    }
}

