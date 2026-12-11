package com.rickyboy.appsweep

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

data class RunningApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isSystem: Boolean,        // built-in app (came with the device)
    val isProtected: Boolean      // on the Never close list
)

/**
 * The launched apps list in the pop-up: tap a row for options, the pin to switch Never close
 * on or off, and the ✕ to close just that app. [bind] also draws the non-tappable preview rows
 * on the main screen.
 */
class AppAdapter(
    private val onTap: (RunningApp) -> Unit,
    private val onClose: (RunningApp) -> Unit,
    private val onNever: (RunningApp) -> Unit,
    private val onCache: (RunningApp) -> Unit = {},
    /** Pro: the ✕ clears cache and closes in one tap, so the broom is hidden. */
    private val isPro: () -> Boolean = { false },
    /** Free: apps whose cache was cleared here, so their ✕ is ready. */
    private val cacheCleared: (RunningApp) -> Boolean = { false },
    /** Main screen: each row drawn as a folder, like the old front folder. */
    private val folders: Boolean = false
) : RecyclerView.Adapter<AppAdapter.Holder>() {

    init {
        setHasStableIds(true) // keeps the TV remote's place during live updates
    }

    override fun getItemId(position: Int): Long = items[position].packageName.hashCode().toLong()

    var items: List<RunningApp> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.appIcon)
        val name: TextView = view.findViewById(R.id.appName)
        val detail: TextView = view.findViewById(R.id.appDetail)
        val never: ImageView = view.findViewById(R.id.appNever)
        val close: ImageView = view.findViewById(R.id.appAction)
        val cache: ImageView = view.findViewById(R.id.appCache)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = items[position]
        bind(holder.itemView, app, isPro(), cacheCleared(app))
        holder.cache.setOnClickListener { onCache(app) }
        holder.never.setOnClickListener { onNever(app) }
        holder.close.setOnClickListener { onClose(app) }
        holder.itemView.setOnClickListener { onTap(app) }
        if (folders) folderize(holder.itemView)
    }

    companion object {
        /** Fills one row's icon, name, pin and ✕ (no click handling). */
        fun bind(row: View, app: RunningApp, pro: Boolean = false, cleared: Boolean = false) {
            val ctx = row.context
            row.findViewById<ImageView>(R.id.appIcon).setImageDrawable(app.icon)
            row.findViewById<TextView>(R.id.appName).text = app.label
            row.findViewById<TextView>(R.id.appDetail).text = when {
                app.isProtected -> ctx.getString(R.string.row_never)
                app.isSystem -> ctx.getString(R.string.row_builtin)
                else -> ctx.getString(R.string.row_launched)
            }
            // the same gold pin and round ✕ as the hint line at the top of the pop-up
            val never = row.findViewById<ImageView>(R.id.appNever)
            never.alpha = if (app.isProtected) 1f else 0.55f
            never.setBackgroundResource(if (app.isProtected) R.drawable.bg_pinned else 0)
            never.contentDescription = if (app.isProtected) ctx.getString(R.string.cd_pinned, app.label)
                else ctx.getString(R.string.cd_pin, app.label)
            // free: broom first (it fades once done), then the ✕ lights up. Pro: just the ✕, which does both.
            val cache = row.findViewById<ImageView>(R.id.appCache)
            cache.visibility = if (pro) View.GONE else View.VISIBLE
            cache.alpha = if (app.isProtected || cleared) 0.3f else 1f
            cache.contentDescription = if (cleared) ctx.getString(R.string.cd_cache_cleared, app.label)
                else ctx.getString(R.string.cd_clear_cache, app.label)
            val close = row.findViewById<ImageView>(R.id.appAction)
            close.alpha = if (app.isProtected) 0.25f else if (!pro && !cleared) 0.45f else 1f
            close.contentDescription = if (app.isProtected) ctx.getString(R.string.cd_on_never, app.label)
                else ctx.getString(R.string.cd_close, app.label)
        }

        /**
         * Draws a row as a tidy card (Ricky, 11 Dec): dark slate fill, rounded corners and a thin
         * blue-grey edge. On TV the remote's pink focus outline goes round the card.
         */
        fun folderize(row: View) {
            // Ricky (11 Dec): phones keep the cyan folder rows; TV / tablets (layout-w600dp) get the tidy cards
            if (row.resources.configuration.screenWidthDp < 600) { folderizePhone(row); return }
            val d = row.resources.displayMetrics.density
            if (row.getTag(R.id.appIcon) == null) {
                row.setTag(R.id.appIcon, true)
                row.background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 12 * d
                    setColor(0xEB101E2E.toInt())
                    setStroke(maxOf(1, (1f * d).toInt()), 0xFF37648A.toInt())
                }
                val touch = row.context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TOUCHSCREEN)
                if (touch) {
                    val a = row.context.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
                    row.foreground = a.getDrawable(0)
                    a.recycle()
                } else {
                    row.foreground = FireFocusDrawable(d)
                }
                for (id in intArrayOf(R.id.appNever, R.id.appCache, R.id.appAction))
                    row.findViewById<View>(id)?.foreground = FireFocusDrawable(d, round = true)
                (row.layoutParams as? ViewGroup.MarginLayoutParams)?.let { it.topMargin = (5 * d).toInt(); it.bottomMargin = (5 * d).toInt() }
            }
            row.setPadding((12 * d).toInt(), (12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt())
        }

        /** Phones: a cyan-edged folder with a tab (same look as the old front folder). */
        private fun folderizePhone(row: View) {
            val d = row.resources.displayMetrics.density
            val tab = 9f
            if (row.background !is FolderDrawable) {
                row.background = FolderDrawable(d, Hud.CYAN, 0xF20C1A27.toInt(), tab)
                val a = row.context.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
                // tap ripple on touch screens only; on TV its grey square would hide the folder shape,
                // and the folder's own edge glows fire orange when the remote selects it (Ricky)
                if (row.context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TOUCHSCREEN))
                    row.foreground = a.getDrawable(0)
                for (id in intArrayOf(R.id.appNever, R.id.appCache, R.id.appAction))
                    row.findViewById<View>(id)?.foreground = FireFocusDrawable(d, round = true)
                a.recycle()
            }
            row.setPadding((12 * d).toInt(), ((10 + tab) * d).toInt(), (6 * d).toInt(), (10 * d).toInt())
        }

        /** A preview row for the main screen: looks the same, but nothing in it can be tapped. */
        fun preview(parent: ViewGroup, app: RunningApp, pro: Boolean = false, cleared: Boolean = false): View {
            val row = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
            bind(row, app, pro, cleared)
            for (v in listOf<View>(row, row.findViewById(R.id.appNever), row.findViewById(R.id.appCache), row.findViewById(R.id.appAction))) {
                v.isClickable = false
                v.isFocusable = false
                v.background = if (v === row || v.id == R.id.appNever) v.background else null
            }
            row.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            return row
        }

        fun formatBytes(bytes: Long): String = when {
            bytes >= 1024L * 1024 * 1024 -> String.format("%.1f GB", bytes / 1024.0 / 1024.0 / 1024.0)
            bytes >= 1024L * 1024 -> "${bytes / 1024 / 1024} MB"
            bytes >= 1024 -> "${bytes / 1024} KB"
            else -> "$bytes B"
        }
    }
}
