package com.example.showcaseapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Message
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(
    private val items: MutableList<Message>,
    private val myUserId: Int
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_SENT = 1
        const val TYPE_RECEIVED = 2
    }

    class SentVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvMessage: TextView = v.findViewById(R.id.tvMessage)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
    }

    class ReceivedVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvMessage: TextView = v.findViewById(R.id.tvMessage)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
        val imgAvatar: ImageView = v.findViewById(R.id.imgAvatar)
    }

    override fun getItemViewType(position: Int) =
        if (items[position].sender_id == myUserId) TYPE_SENT else TYPE_RECEIVED

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_SENT) {
            SentVH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_sent, parent, false))
        } else {
            ReceivedVH(LayoutInflater.from(parent.context)
                .inflate(R.layout.item_message_received, parent, false))
        }
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = items[position]
        val time = formatTime(msg.created_at)

        if (holder is SentVH) {
            holder.tvMessage.text = msg.message_text
            holder.tvTime.text = time
        } else if (holder is ReceivedVH) {
            holder.tvMessage.text = msg.message_text
            holder.tvTime.text = time
            if (!msg.sender_pic.isNullOrEmpty()) {
                Glide.with(holder.itemView.context)
                    .load(msg.sender_pic)
                    .circleCrop()
                    .placeholder(R.drawable.ic_placeholder)
                    .into(holder.imgAvatar)
            }
        }
    }

    private fun formatTime(timestamp: String?): String {
        if (timestamp == null) return ""
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(timestamp) ?: return ""
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
        } catch (e: Exception) { "" }
    }

    fun setData(newItems: List<Message>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun addMessage(msg: Message) {
        items.add(msg)
        notifyItemInserted(items.size - 1)
    }
}