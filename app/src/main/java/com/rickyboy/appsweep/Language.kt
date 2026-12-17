package com.rickyboy.appsweep

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.LocaleListCompat

/**
 * App Closer's languages (Ricky). The yellow speech-bubble button under the ✕ picks one; the
 * badge on its top-right corner shows the two letters of the language in use.
 * Words live in tools/i18n/catalog.py, which writes res/values-xx/strings.xml.
 */
object Language {
    /** language tag, two letters on the badge, name in its own language */
    val ALL = listOf(
        Triple("en", "EN", "English"),
        Triple("es", "ES", "Español"),
        Triple("de", "DE", "Deutsch"),
        Triple("fr", "FR", "Français"),
        Triple("pt-BR", "PT", "Português (Brasil)"),
        Triple("id", "ID", "Bahasa Indonesia"),   // Ricky, 17 Dec (words in tools/i18n/catalog_id.py)
    )

    /** The language the app is showing now: the one picked, else the phone's if it's one of the 5, else English. */
    fun currentIndex(ctx: Context): Int {
        // The language picked with the button comes first (Ricky, 17 Dec: the button stayed on EN
        // because the screen's own settings could still say English). Otherwise the device's.
        val picked = AppCompatDelegate.getApplicationLocales()
        val raw = if (!picked.isEmpty) picked[0]?.language else null
        // Indonesian: older Androids report the old code "in" instead of "id"
        val lang = (raw ?: ctx.resources.configuration.locales[0].language).let { if (it == "in") "id" else it }
        return ALL.indexOfFirst { it.first.substringBefore('-') == lang }.coerceAtLeast(0)
    }

    fun code(ctx: Context): String = ALL[currentIndex(ctx)].second

    /** Picture for a language's two letters (EN, ES…). */
    fun iconFor(code: String): Int = when (code) {
        "ES" -> R.drawable.ic_lang_es
        "DE" -> R.drawable.ic_lang_de
        "FR" -> R.drawable.ic_lang_fr
        "PT" -> R.drawable.ic_lang_pt
        "ID" -> R.drawable.ic_lang_id
        else -> R.drawable.ic_lang_en
    }

    /** Ricky's language button (17 Dec) with the letters of the language in use: big letters in
     *  the blue-ringed circle, the yellow speech bubble as the small badge.
     *  Made by art-scripts/make_lang_icons.py. */
    fun iconRes(ctx: Context): Int = iconFor(code(ctx))

    fun showPicker(activity: Activity, onPicked: (code: String) -> Unit = {}) {
        val now = currentIndex(activity)
        AlertDialog.Builder(activity)
            .setTitle(R.string.language)
            .setSingleChoiceItems(ALL.map<Triple<String, String, String>, CharSequence> { it.third }.toTypedArray(), now) { d, which ->
                d.dismiss()
                if (which != now) {
                    onPicked(ALL[which].second)   // the button shows the new letters straight away
                    // Android restarts the screen in the new language (and remembers it)
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(ALL[which].first))
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}

/**
 * Ricky's yellow language button with a small white circle on its top-right corner, ringed in the
 * ? button's blue, holding the language letters (EN, ES…) in the app's Rajdhani font.
 * Drawn to fill a 34dp box like the ✕ and ? beside it: the button keeps the same 4dp margin they have.
 */
class LangBadgeDrawable(ctx: Context, private val code: String) : Drawable() {
    private val base = ContextCompat.getDrawable(ctx, R.drawable.ic_lang_round)!!
    private val d = ctx.resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF4F7FA.toInt() }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFF3AA8F2.toInt(); strokeWidth = 1.6f * d
    }
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66000000 }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF14181E.toInt()
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(ctx, R.font.rajdhani_bold)
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val w = b.width().toFloat()
        val inset = w * 4f / 34f
        base.setBounds((b.left + inset).toInt(), (b.top + inset).toInt(), (b.right - inset).toInt(), (b.bottom - inset).toInt())
        base.draw(canvas)
        // badge centre on the button's ring, at "half past one"
        val r = (w - 2 * inset) / 2f
        val cx = b.left + w / 2f + r * 0.72f
        val cy = b.top + w / 2f - r * 0.72f
        val br = w * 0.22f
        canvas.drawCircle(cx, cy + 0.6f * d, br, shadow)
        canvas.drawCircle(cx, cy, br, fill)
        canvas.drawCircle(cx, cy, br - ring.strokeWidth / 2f, ring)
        text.textSize = br * 1.15f
        val room = br * 1.55f
        val tw = text.measureText(code)
        if (tw > room) text.textSize *= room / tw
        val fm = text.fontMetrics
        canvas.drawText(code, cx, cy - (fm.ascent + fm.descent) / 2f, text)
    }

    override fun setAlpha(alpha: Int) { base.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { base.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
