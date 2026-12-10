package com.rickyboy.appsweep

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.view.animation.LinearInterpolator
import kotlin.math.min
import kotlin.math.sin

/**
 * Phones: Ricky's round APP CLOSER badge is the Close All & Clean button. The red button with its
 * white X gently bobs up and down in its socket and glows, as if it's ready to be pressed; pressed,
 * it sinks in. Two pictures from art-scripts/cut_badge.py: the ring (with a dark well where the red
 * button sits) and the red button itself.
 */
class CloseAllBadgeDrawable(ctx: Context) : Drawable() {
    private val ring: Bitmap = BitmapFactory.decodeResource(ctx.resources, R.drawable.close_all_ring)
    private val red: Bitmap = BitmapFactory.decodeResource(ctx.resources, R.drawable.close_all_red)
    private val bmp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(70, 0, 0, 0) }
    private var phase = 0f
    private var pressed = false
    private var running = true

    /** Red button radius as a share of the picture's width (from cut_badge.py) */
    private val redR = 0.2666f

    private val anim = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
        duration = 1800
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { phase = it.animatedValue as Float; invalidateSelf() }
        start()
    }

    /** Stops the bobbing (e.g. while apps are being closed) or starts it again. */
    fun setBobbing(on: Boolean) {
        running = on
        if (on && !anim.isStarted) anim.start()
        if (!on) { anim.cancel(); phase = 0f; invalidateSelf() }
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val s = min(b.width(), b.height()).toFloat()
        val left = b.exactCenterX() - s / 2f
        val top = b.exactCenterY() - s / 2f
        val dst = RectF(left, top, left + s, top + s)
        canvas.drawBitmap(ring, null, dst, bmp)

        val wave = if (running) sin(phase) else 0f            // -1..1
        // ready to press: up to ~2.5% of the badge up and down, and a red glow that breathes with it
        val lift = if (pressed) s * 0.02f else -s * 0.018f * (0.5f + 0.5f * wave)
        val cx = dst.centerX()
        val cy = dst.centerY()
        val r = s * redR
        val glowA = if (pressed) 60 else (90 + 90 * (0.5f + 0.5f * wave)).toInt()
        glow.shader = RadialGradient(cx, cy + lift, r * 1.32f,
            intArrayOf(Color.argb(glowA, 255, 40, 60), Color.argb(glowA, 255, 40, 60), Color.argb(0, 255, 30, 50)),
            floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy + lift, r * 1.32f, glow)

        canvas.drawBitmap(red, null, RectF(dst.left, dst.top + lift, dst.right, dst.bottom + lift), bmp)
        if (pressed) canvas.drawCircle(cx, cy + lift, r, dim)
    }

    override fun isStateful() = true
    override fun onStateChange(state: IntArray): Boolean {
        val p = state.contains(android.R.attr.state_pressed)
        if (p != pressed) { pressed = p; invalidateSelf(); return true }
        return false
    }

    override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
        if (visible && running && !anim.isStarted) anim.start()
        if (!visible) anim.cancel()
        return super.setVisible(visible, restart)
    }

    override fun setAlpha(alpha: Int) { bmp.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { bmp.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
    override fun getIntrinsicWidth() = -1
    override fun getIntrinsicHeight() = -1
}
