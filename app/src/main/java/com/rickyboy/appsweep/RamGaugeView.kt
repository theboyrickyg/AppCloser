package com.rickyboy.appsweep

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Iron ram 1, whose horn is the RAM gauge. Blue = used, green = free, with "USED" and "FREE"
 * badges where Ricky drew them. On phones it's the only ram: [showBurst] adds the apps bursting
 * out of the top of its head (from iron ram 3), which shake and fly off while Close All runs.
 */
class RamGaugeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val blue = intArrayOf(40, 140, 255)
    private val green = intArrayOf(40, 205, 95)

    private val w = RamArt.RAM_W
    private val h = RamArt.RAM_H
    private val basePx = IntArray(w * h)
    private val outPx: IntArray
    private val tinted: Bitmap
    private val hornIdx: IntArray     // pixel indexes that are horn
    private val hornT: FloatArray     // position along the horn for each of those pixels
    private val hornLum: FloatArray   // brightness of the horn texture there

    private var shown = 0f            // percent drawn now (animates)

    /** Draw the apps bursting out of its head (phones: one combined ram). */
    var showBurst = false
        set(v) { field = v; invalidate() }
    private enum class Mode { IDLE, CLEANING, DONE }
    private var mode = Mode.IDLE
    private val burst: Bitmap
    private var burstAlpha = 1f
    private var cleanShown = 0f
    private var progressAnim: ValueAnimator? = null
    private var alphaAnim: ValueAnimator? = null
    private val burstPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private var tintedFor = -1
    private var animator: ValueAnimator? = null

    private val bmpPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val blueText = Color.rgb(70, 160, 255)
    private val greenText = Color.rgb(60, 220, 110)
    private val hornNum = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER; textSize = 60f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val hornWord = Paint(hornNum).apply { textSize = 30f; letterSpacing = 0.08f }
    private val hornNumOutline = Paint(hornNum).apply {
        color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 11f; strokeJoin = Paint.Join.ROUND
    }
    private val hornWordOutline = Paint(hornWord).apply {
        color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 8f; strokeJoin = Paint.Join.ROUND
    }
    private val needleDark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(15, 15, 20) }
    private val needleLight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(232, 234, 240) }
    private val bigFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 92f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val smallFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(229, 57, 53); textSize = 34f; letterSpacing = 0.12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f }
    private val badgeNum = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val badgeWord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER; textSize = 22f; letterSpacing = 0.1f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    init {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val base = BitmapFactory.decodeResource(resources, R.drawable.ram_base, opts)
        base.getPixels(basePx, 0, w, 0, 0, w, h)
        val tmap = BitmapFactory.decodeResource(resources, R.drawable.ram_tmap, opts)
        val tPx = IntArray(w * h)
        tmap.getPixels(tPx, 0, w, 0, 0, w, h)
        tmap.recycle()

        val idx = ArrayList<Int>()
        for (i in tPx.indices) if (Color.red(tPx[i]) > 0) idx.add(i)
        hornIdx = idx.toIntArray()
        hornT = FloatArray(hornIdx.size)
        hornLum = FloatArray(hornIdx.size)
        for (k in hornIdx.indices) {
            val i = hornIdx[k]
            hornT[k] = (Color.red(tPx[i]) - 1) / 253f
            val p = basePx[i]
            val lum = (0.3f * Color.red(p) + 0.59f * Color.green(p) + 0.11f * Color.blue(p)) / 180f
            hornLum[k] = lum.coerceIn(0.25f, 1.4f) * 1.05f
        }
        burst = BitmapFactory.decodeResource(resources, R.drawable.clean_burst, opts)
        outPx = basePx.copyOf()
        tinted = base.copy(Bitmap.Config.ARGB_8888, true)
        base.recycle()
        retint(0)
    }

    /** 0–100 */
    fun setPercent(value: Float) {
        val target = value.coerceIn(0f, 100f)
        animator?.cancel()
        animator = ValueAnimator.ofFloat(shown, target).apply {
            duration = 800
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                shown = it.animatedValue as Float
                val pct = shown.roundToInt()
                if (pct != tintedFor) retint(pct)
                invalidate()
            }
            start()
        }
    }

    private fun boundaryFor(pct: Int) =
        RamArt.SCALE_START + pct / 100f * (RamArt.SCALE_END - RamArt.SCALE_START)

    /** Paints the horn: blue up to the used amount, green after it, natural colour on the thin tip. */
    private fun retint(pct: Int) {
        tintedFor = pct
        val boundary = boundaryFor(pct)
        for (k in hornIdx.indices) {
            val i = hornIdx[k]
            val t = hornT[k]
            if (t > RamArt.SCALE_END) {
                outPx[i] = basePx[i]
                continue
            }
            val c = if (t <= boundary) blue else green
            val l = hornLum[k]
            val a = Color.alpha(basePx[i])
            outPx[i] = Color.argb(
                a,
                (c[0] * l).toInt().coerceIn(0, 255),
                (c[1] * l).toInt().coerceIn(0, 255),
                (c[2] * l).toInt().coerceIn(0, 255)
            )
        }
        tinted.setPixels(outPx, 0, w, 0, 0, w, h)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, width * RamArt.DIAL_H / RamArt.DIAL_W)
    }

    // ---------- Closing (same controls as the old right-hand ram) ----------

    fun startCleaning() {
        mode = Mode.CLEANING
        progressAnim?.cancel(); alphaAnim?.cancel()
        burstAlpha = 1f; cleanShown = 0f
        invalidate()
    }

    fun setProgress(value: Float) {
        val target = value.coerceIn(0f, 100f)
        progressAnim?.cancel()
        progressAnim = ValueAnimator.ofFloat(cleanShown, target).apply {
            duration = 350
            interpolator = DecelerateInterpolator()
            addUpdateListener { cleanShown = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    fun finish() {
        setProgress(100f)
        mode = Mode.DONE
        fadeBurstTo(0f, 450)
    }

    fun reset() {
        mode = Mode.IDLE
        progressAnim?.cancel()
        cleanShown = 0f
        fadeBurstTo(1f, 700)
    }

    private fun fadeBurstTo(target: Float, ms: Long) {
        alphaAnim?.cancel()
        alphaAnim = ValueAnimator.ofFloat(burstAlpha, target).apply {
            duration = ms
            addUpdateListener { burstAlpha = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    /** The apps bursting out of the top of the head, drawn behind the ram (dial coordinates). */
    private fun drawBurst(canvas: Canvas) {
        val now = android.os.SystemClock.uptimeMillis()
        val p = cleanShown / 100f
        var alpha = burstAlpha
        canvas.save()
        canvas.translate(RamArt.BURST_ON_RAM_X, RamArt.BURST_ON_RAM_Y)
        canvas.scale(RamArt.BURST_ON_RAM_SCALE, RamArt.BURST_ON_RAM_SCALE)
        when (mode) {
            Mode.IDLE -> canvas.translate(0f, sin(now / 2400.0 * 2 * Math.PI).toFloat() * 5f)
            Mode.CLEANING -> {
                // shake, then drift up and away while fading as the clean goes on
                val jx = (kotlin.random.Random.nextFloat() - 0.5f) * 7f
                val jy = (kotlin.random.Random.nextFloat() - 0.5f) * 7f
                canvas.translate(jx + 30f * p, jy - 40f * p)
                val grow = 1f + 0.35f * p
                canvas.scale(grow, grow)
                alpha *= (1f - 0.85f * p)
            }
            Mode.DONE -> {
                canvas.translate(30f, -40f)
                canvas.scale(1.35f, 1.35f)
            }
        }
        canvas.translate(-RamArt.CLEAN_BURST_X, -RamArt.CLEAN_BURST_Y)
        if (alpha > 0.01f) {
            burstPaint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
            canvas.drawBitmap(burst, 0f, 0f, burstPaint)
        }
        canvas.restore()
    }

    override fun onDetachedFromWindow() {
        progressAnim?.cancel()
        alphaAnim?.cancel()
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val s = width.toFloat() / RamArt.DIAL_W
        canvas.save()
        canvas.scale(s, s)

        // The space above the ram is left clear for the GB reading (and, on phones, the apps burst)
        if (showBurst) drawBurst(canvas)
        // The ram, sitting at the bottom so its head matches the other ram's size
        canvas.translate(RamArt.RAM_OX, RamArt.RAM_OY)
        canvas.scale(RamArt.RAM_SCALE, RamArt.RAM_SCALE)
        canvas.drawBitmap(tinted, 0f, 0f, bmpPaint)

        // "51% USED" and "49% FREE" badges, in the same places as on Ricky's picture
        val used = shown.roundToInt()
        drawBadge(canvas, RamArt.USED_BADGE, "$used%", context.getString(R.string.used_badge), blueText)
        drawBadge(canvas, RamArt.FREE_BADGE, "${100 - used}%", context.getString(R.string.free_badge), greenText)

        canvas.restore()

        if (showBurst) when (mode) {
            Mode.CLEANING -> postInvalidateOnAnimation()
            Mode.IDLE -> if (isShown) postInvalidateDelayed(40)
            Mode.DONE -> Unit
        }
    }

    /** A dark rounded badge with a coloured edge: big white number over a small coloured word. */
    private fun drawBadge(canvas: Canvas, r: FloatArray, num: String, word: String, color: Int) {
        val rect = android.graphics.RectF(r[0], r[1], r[2], r[3])
        val rad = 14f
        badgeFill.color = Color.argb(235, 8, 18, 34)
        canvas.drawRoundRect(rect, rad, rad, badgeFill)
        badgeEdge.color = color
        canvas.drawRoundRect(rect, rad, rad, badgeEdge)
        val cx = rect.centerX()
        badgeNum.textSize = if (num.length >= 4) 34f else 40f
        canvas.drawText(num, cx, rect.top + rect.height() * 0.52f, badgeNum)
        badgeWord.color = color
        // longer words (BELEGT, UTILISÉ) are squeezed to fit inside the badge
        val room = rect.width() - 16f
        val w = badgeWord.measureText(word)
        val sx = if (w > room) room / w else 1f
        canvas.save()
        canvas.scale(sx, 1f, cx, rect.bottom - 12f)
        canvas.drawText(word, cx, rect.bottom - 12f, badgeWord)
        canvas.restore()
    }
}
