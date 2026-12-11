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
    private val padlock: Bitmap = BitmapFactory.decodeResource(ctx.resources, R.drawable.ic_padlock)
    private val font = androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.rajdhani_bold)
    // Ricky: same colours, just darker
    private val darkened = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setScale(0.38f, 0.38f, 0.38f, 1f) })
    private val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 10, 20, 32) }
    private val pillEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = GOLD }
    private val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD; typeface = font; textAlign = Paint.Align.LEFT }

    /**
     * Free users who've used their free Close All: the badge is darkened and still, with a gold
     * padlock pill UNDER it counting down ("Free again in 2d 14h"), so the badge can still be read.
     * The view is made taller by [pillSpace] of its width while locked. Null = normal.
     */
    var lockedLabel: String? = null
        set(v) {
            if (v == field) return
            field = v
            bmp.colorFilter = if (v != null) darkened else null
            setBobbing(v == null)
        }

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
        val locked = lockedLabel != null
        val s = if (locked) min(b.width().toFloat(), b.height() / (1f + PILL_SPACE)) else min(b.width(), b.height()).toFloat()
        val left = b.exactCenterX() - s / 2f
        val top = if (locked) b.top.toFloat() else b.exactCenterY() - s / 2f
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
        lockedLabel?.let { drawPill(canvas, dst, it) }
    }

    private fun drawPill(canvas: Canvas, dst: RectF, text: String) {
        val s = dst.width()
        pillText.textSize = s * 0.095f
        val fm = pillText.fontMetrics
        val lockH = (fm.descent - fm.ascent) * 0.62f
        val lockW = lockH * padlock.width / padlock.height.coerceAtLeast(1)
        val gap = s * 0.025f
        val padX = s * 0.05f
        val textW = pillText.measureText(text)
        // never wider than the badge: squeeze the words if a language makes them long
        val maxText = s * 1.0f - lockW - gap - 2 * padX
        pillText.textScaleX = if (textW > maxText) maxText / textW else 1f
        val w = lockW + gap + textW * pillText.textScaleX + 2 * padX
        val h = (fm.descent - fm.ascent) * 1.15f
        val cx = dst.centerX()
        val bottom = dst.bottom + s * PILL_SPACE - s * 0.01f
        val pill = RectF(cx - w / 2, bottom - h, cx + w / 2, bottom)
        pillEdge.strokeWidth = s * 0.012f
        canvas.drawRoundRect(pill, h / 2, h / 2, pillFill)
        canvas.drawRoundRect(pill, h / 2, h / 2, pillEdge)
        val lockTop = pill.centerY() - lockH / 2
        canvas.drawBitmap(padlock, null, RectF(pill.left + padX, lockTop, pill.left + padX + lockW, lockTop + lockH), null)
        val baseline = pill.centerY() - (fm.ascent + fm.descent) / 2
        canvas.drawText(text, pill.left + padX + lockW + gap, baseline, pillText)
    }

    companion object {
        /** The gold used for Pro everywhere (MainActivity.PRO_GOLD). */
        val GOLD = Color.rgb(242, 184, 37)
        /** Extra height under the badge, as a share of its width, for the countdown pill. */
        const val PILL_SPACE = 0.17f
    }

    override fun isStateful() = true
    override fun onStateChange(state: IntArray): Boolean {
        val p = state.contains(android.R.attr.state_pressed)
        if (p != pressed) { pressed = p; invalidateSelf(); return true }
        return false
    }

    override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
        if (visible && running && lockedLabel == null && !anim.isStarted) anim.start()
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
