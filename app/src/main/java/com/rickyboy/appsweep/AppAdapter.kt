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

/** The launched apps list: tap a row for options, tap its ✕ to close just that app. */
class AppAdapter(
    private val onTap: (RunningApp) -> Unit,
    private val onClose: (RunningApp) -> Unit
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
        val close: TextView = view.findViewById(R.id.appAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = items[position]
        val ctx = holder.itemView.context
        holder.icon.setImageDrawable(app.icon)
        holder.name.text = app.label
        holder.detail.text = when {
            app.isProtected -> "Never close · Close All skips it"
            app.isSystem -> "Built-in app"
            else -> "Launched"
        }
        if (app.isProtected) {
            holder.close.text = "🔒"
            holder.close.setTextColor(ContextCompat.getColor(ctx, R.color.neon_cyan))
            holder.close.contentDescription = "${app.label} is on the Never close list"
        } else {
            holder.close.text = "✕"
            holder.close.setTextColor(ContextCompat.getColor(ctx, R.color.accent_red))
            holder.close.contentDescription = "Close ${app.label}"
        }
        holder.close.setOnClickListener { if (app.isProtected) onTap(app) else onClose(app) }
        holder.itemView.setOnClickListener { onTap(app) }
    }

    companion object {
        fun formatBytes(bytes: Long): String = when {
            bytes >= 1024L * 1024 * 1024 -> String.format("%.1f GB", bytes / 1024.0 / 1024.0 / 1024.0)
            bytes >= 1024L * 1024 -> "${bytes / 1024 / 1024} MB"
            bytes >= 1024 -> "${bytes / 1024} KB"
            else -> "$bytes B"
        }
    }
}
