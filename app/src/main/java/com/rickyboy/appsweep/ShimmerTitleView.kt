package com.rickyboy.appsweep

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.util.AttributeSet
import android.view.animation.LinearInterpolator
import androidx.appcompat.widget.AppCompatImageView

/**
 * The metal APP CLOSER title with a shimmer (Ricky): every few seconds a soft band of light sweeps
 * across the letters, left to right. The light is only drawn on the letters themselves (SRC_ATOP).
 */
class ShimmerTitleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private val light = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP) }
    private var t = 0f

    /** One 4.5 s cycle: the sweep takes the first 1.6 s, then the title rests. */
    private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 4500
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
    override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }

    override fun onDraw(canvas: Canvas) {
        val sweep = t / (1.6f / 4.5f)
        if (sweep >= 1f || width == 0) { super.onDraw(canvas); return }
        val layer = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        super.onDraw(canvas)
        val w = width.toFloat()
        val band = w * 0.22f
        val x = -band + (w + 2 * band) * sweep
        val slant = height * 0.6f
        light.shader = LinearGradient(x - band / 2, 0f, x + band / 2 + slant, height.toFloat(),
            intArrayOf(Color.TRANSPARENT, Color.argb(200, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, height.toFloat(), light)
        canvas.restoreToCount(layer)
    }
}
