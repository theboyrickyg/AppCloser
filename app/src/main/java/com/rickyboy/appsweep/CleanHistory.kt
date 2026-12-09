package com.rickyboy.appsweep

import android.content.Context

/** The last few CLOSE ALL & CLEAN results, for the PREVIOUS CLEAN RESULTS tab (Ricky). */
object CleanHistory {
    const val KEEP = 3

    data class Entry(val time: Long, val closed: Int, val before: Long, val after: Long, val cacheFreed: Long)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("clean_history", Context.MODE_PRIVATE)

    fun add(ctx: Context, e: Entry) {
        val all = (listOf(e) + load(ctx)).take(KEEP)
        prefs(ctx).edit().putString("entries",
            all.joinToString("\n") { "${it.time}|${it.closed}|${it.before}|${it.after}|${it.cacheFreed}" }).apply()
    }

    /** Newest first. */
    fun load(ctx: Context): List<Entry> =
        (prefs(ctx).getString("entries", "") ?: "").lines().mapNotNull { line ->
            val p = line.split("|")
            if (p.size != 5) null else try {
                Entry(p[0].toLong(), p[1].toInt(), p[2].toLong(), p[3].toLong(), p[4].toLong())
            } catch (_: NumberFormatException) {
                null
            }
        }
}
