package com.rickyboy.appsweep

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Android 15+ draws every app under the status bar and navigation bar (apps targeting Android 16,
 * which Play requires from 2026, can't opt out). This keeps App Closer's screen exactly where it
 * was: the page sits between the bars, and the bars show the plain app background colour behind them.
 */
fun Activity.keepClearOfSystemBars(onKeyboard: ((Boolean) -> Unit)? = null) {
    val content = findViewById<View>(android.R.id.content)
    var keyboardShown = false
    ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        // the on-screen keyboard (search bar): the page ends just above it instead of under it
        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
        v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
        val shown = insets.isVisible(WindowInsetsCompat.Type.ime())
        if (shown != keyboardShown) {
            keyboardShown = shown
            onKeyboard?.invoke(shown)
        }
        WindowInsetsCompat.CONSUMED
    }
    ViewCompat.requestApplyInsets(content)
}
