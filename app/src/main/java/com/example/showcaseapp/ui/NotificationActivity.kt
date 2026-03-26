package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.NotificationAdapter
import com.example.showcaseapp.data.Notification
import com.example.showcaseapp.viewmodel.NotificationViewModel

class NotificationsActivity : AppCompatActivity() {

    private val viewModel: NotificationViewModel by viewModels()

    private lateinit var recyclerNotifications: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var btnMarkAllRead: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        recyclerNotifications = findViewById(R.id.recyclerNotifications)
        emptyState            = findViewById(R.id.emptyState)
        btnMarkAllRead        = findViewById(R.id.btnMarkAllRead)

        recyclerNotifications.layoutManager = LinearLayoutManager(this)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val prefs  = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)

        viewModel.notifications.observe(this) { notifications ->
            if (notifications.isEmpty()) {
                emptyState.visibility            = View.VISIBLE
                recyclerNotifications.visibility = View.GONE
            } else {
                emptyState.visibility            = View.GONE
                recyclerNotifications.visibility = View.VISIBLE
                recyclerNotifications.adapter = NotificationAdapter(notifications) { notif ->
                    handleNotificationClick(notif, userId)
                }
            }
        }

        btnMarkAllRead.setOnClickListener {
            viewModel.markAllRead(userId)
            Toast.makeText(this, "All marked as read", Toast.LENGTH_SHORT).show()
        }

        if (userId > 0) viewModel.loadNotifications(userId)
    }

    private fun handleNotificationClick(notif: Notification, userId: Int) {
        viewModel.markOneRead(userId, notif.notification_id)

        when (notif.type) {
            "trade_request", "trade" -> {
                startActivity(Intent(this, TradeInboxActivity::class.java).apply {
                    putExtra("highlight_request_id", notif.reference_id ?: 0)
                })
            }
            "new_message", "message" -> {
                // ✅ Go directly to chat if we have enough info
                val otherUserId = notif.from_user_id ?: 0
                val listingId = notif.reference_id ?: 0

                if (otherUserId > 0 && listingId > 0) {
                    startActivity(Intent(this, ChatActivity::class.java).apply {
                        putExtra("other_user_id", otherUserId)
                        putExtra("other_user_name", notif.from_name ?: notif.from_username ?: "User")
                        putExtra("other_user_pic", notif.from_pic ?: "")
                        putExtra("listing_id", listingId)
                        putExtra("listing_title", "")
                    })
                } else {
                    // Fallback to conversation list
                    startActivity(Intent(this, MessagesActivity::class.java))
                }
            }
            "listing_approved", "listing_rejected" -> {
                startActivity(Intent(this, ProfileActivity::class.java))
            }
            "review" -> {
                startActivity(Intent(this, ProfileActivity::class.java))
            }
            // ✅ All order notifications go to OrderHistoryActivity, not TradeInbox
            "order", "new_order", "order_completed", "order_shipped" -> {
                startActivity(Intent(this, OrderHistoryActivity::class.java))
            }
            else -> {
                val displayText = notif.body ?: notif.message ?: "Notification"
                Toast.makeText(this, displayText, Toast.LENGTH_SHORT).show()
            }
        }
    }
}