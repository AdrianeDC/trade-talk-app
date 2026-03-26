package com.example.showcaseapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Conversation
import java.text.SimpleDateFormat
import java.util.*

class ConversationAdapter(
    private val items: MutableList<Conversation>,
    private val onItemClick: (Conversation) -> Unit
) : RecyclerView.Adapter<ConversationAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val imgAvatar: ImageView = v.findViewById(R.id.imgAvatar)
        val tvName: TextView = v.findViewById(R.id.tvName)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val tvListingTitle: TextView = v.findViewById(R.id.tvListingTitle)
        val tvLastMessage: TextView = v.findViewById(R.id.tvLastMessage)
        val tvUnreadBadge: TextView = v.findViewById(R.id.tvUnreadBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = items[position]

        holder.tvName.text = c.other_username ?: "Unknown"
        holder.tvLastMessage.text = c.last_message ?: ""
        holder.tvListingTitle.visibility = View.GONE
        holder.tvTime.text = formatTime(c.last_at)

        if (c.unread_count > 0) {
            holder.tvUnreadBadge.visibility = View.VISIBLE
            holder.tvUnreadBadge.text = if (c.unread_count > 9) "9+" else c.unread_count.toString()
        } else {
            holder.tvUnreadBadge.visibility = View.GONE
        }

        if (!c.other_avatar.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(c.other_avatar)
                .circleCrop()
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.imgAvatar)
        }

        holder.itemView.setOnClickListener { onItemClick(c) }
    }

    private fun formatTime(timestamp: String?): String {
        if (timestamp == null) return ""
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(timestamp) ?: return ""
            val now = Date()
            val diff = now.time - date.time
            when {
                diff < 60_000 -> "Just now"
                diff < 3_600_000 -> "${diff / 60_000}m ago"
                diff < 86_400_000 -> "${diff / 3_600_000}h ago"
                else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
            }
        } catch (e: Exception) { "" }
    }

    fun setData(newItems: List<Conversation>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}