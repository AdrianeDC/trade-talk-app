package com.example.showcaseapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Notification
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class NotificationAdapter(
    private val notifications: List<Notification>,
    private val onClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatar: ImageView = view.findViewById(R.id.notifAvatar)
        val title: TextView   = view.findViewById(R.id.notifTitle)
        val body: TextView    = view.findViewById(R.id.notifBody)
        val time: TextView    = view.findViewById(R.id.notifTime)
        val unreadDot: View   = view.findViewById(R.id.unreadDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notif = notifications[position]

        // ✅ Fallback: some notifications (e.g. ship_order) only set `message`, not title/body
        val displayTitle = when {
            !notif.title.isNullOrEmpty() -> notif.title
            notif.type == "order"            -> "Order Update"
            notif.type == "new_order"        -> "New Order!"
            notif.type == "order_completed"  -> "Order Completed!"
            notif.type == "order_shipped"    -> "Order Shipped!"
            notif.type == "trade_request"    -> "Trade Request"
            notif.type == "message"          -> "New Message"
            notif.type == "review"           -> "New Review"
            else -> "Notification"
        }

        // ✅ Fallback: use body, then message field
        val displayBody = notif.body
            ?: notif.message
            ?: ""

        holder.title.text    = displayTitle
        holder.body.text     = displayBody
        holder.time.text     = formatTime(notif.created_at)

        holder.unreadDot.visibility = if (!notif.is_read) View.VISIBLE else View.GONE
        holder.itemView.alpha       = if (notif.is_read) 0.7f else 1.0f

        if (!notif.from_pic.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(notif.from_pic)
                .circleCrop()
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.avatar)
        } else {
            holder.avatar.setImageResource(R.drawable.ic_placeholder)
        }

        holder.itemView.setOnClickListener { onClick(notif) }
    }

    override fun getItemCount() = notifications.size

    private fun formatTime(dateStr: String?): String {
        if (dateStr == null) return ""
        return try {
            val sdf  = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(dateStr) ?: return ""
            val now  = Date()
            val diffMs    = now.time - date.time
            val diffMins  = diffMs / 60000
            val diffHours = diffMins / 60
            val diffDays  = diffHours / 24
            when {
                diffMins < 1   -> "Just now"
                diffMins < 60  -> "${diffMins}m ago"
                diffHours < 24 -> "${diffHours}h ago"
                diffDays < 7   -> "${diffDays}d ago"
                else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
            }
        } catch (e: Exception) { "" }
    }
}