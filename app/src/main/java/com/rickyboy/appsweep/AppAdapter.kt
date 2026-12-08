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
 * The launched apps list in the pop-up: tap a row for options, the padlock to switch Never close
 * on or off, and the ✕ to close just that app. [bind] also draws the non-tappable preview rows
 * on the main screen.
 */
class AppAdapter(
    private val onTap: (RunningApp) -> Unit,
    private val onClose: (RunningApp) -> Unit,
    private val onNever: (RunningApp) -> Unit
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
        val close: TextView = view.findViewById(R.id.appAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = items[position]
        bind(holder.itemView, app)
        holder.never.setOnClickListener { onNever(app) }
        holder.close.setOnClickListener { onClose(app) }
        holder.itemView.setOnClickListener { onTap(app) }
    }

    companion object {
        /** Fills one row's icon, name, padlock and ✕ (no click handling). */
        fun bind(row: View, app: RunningApp) {
            val ctx = row.context
            row.findViewById<ImageView>(R.id.appIcon).setImageDrawable(app.icon)
            row.findViewById<TextView>(R.id.appName).text = app.label
            row.findViewById<TextView>(R.id.appDetail).text = when {
                app.isProtected -> "Never close · Close All skips it"
                app.isSystem -> "Built-in app"
                else -> "Launched"
            }
            val never = row.findViewById<ImageView>(R.id.appNever)
            never.setImageResource(if (app.isProtected) R.drawable.ic_never_on else R.drawable.ic_never_off)
            never.setColorFilter(
                if (app.isProtected) ContextCompat.getColor(ctx, R.color.neon_cyan) else 0xFF5F7A8C.toInt()
            )
            never.contentDescription = if (app.isProtected) "${app.label} is on Never close. Tap to take it off."
                else "Never close ${app.label}"
            val close = row.findViewById<TextView>(R.id.appAction)
            close.text = "✕"
            close.setTextColor(
                if (app.isProtected) 0xFF5F4048.toInt() else ContextCompat.getColor(ctx, R.color.accent_red)
            )
            close.contentDescription = if (app.isProtected) "${app.label} is on Never close"
                else "Close ${app.label}"
        }

        /** A preview row for the main screen: looks the same, but nothing in it can be tapped. */
        fun preview(parent: ViewGroup, app: RunningApp): View {
            val row = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
            bind(row, app)
            for (v in listOf<View>(row, row.findViewById(R.id.appNever), row.findViewById(R.id.appAction))) {
                v.isClickable = false
                v.isFocusable = false
                v.background = if (v === row) v.background else null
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
