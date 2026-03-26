package com.example.showcaseapp.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.ChatAdapter
import com.example.showcaseapp.data.Message
import com.example.showcaseapp.viewmodel.MessagesViewModel

class ChatActivity : AppCompatActivity() {

    private val viewModel: MessagesViewModel by viewModels()
    private lateinit var recyclerMessages: RecyclerView
    private lateinit var editMessage: EditText
    private lateinit var btnSend: ImageView
    private val messages = mutableListOf<Message>()
    private lateinit var chatAdapter: ChatAdapter

    private var myUserId = 0
    private var otherUserId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        myUserId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        otherUserId = intent.getIntExtra("other_user_id", 0)
        val otherName = intent.getStringExtra("other_user_name") ?: "User"
        val otherPic = intent.getStringExtra("other_user_pic") ?: ""

        recyclerMessages = findViewById(R.id.recyclerMessages)
        editMessage = findViewById(R.id.editMessage)
        btnSend = findViewById(R.id.btnSend)
        android.util.Log.d("ChatDebug", "myUserId=$myUserId otherUserId=$otherUserId")
        findViewById<TextView>(R.id.tvOtherUserName).text = otherName

        val imgOtherUser = findViewById<ImageView>(R.id.imgOtherUser)
        if (otherPic.isNotEmpty()) {
            Glide.with(this).load(otherPic).circleCrop()
                .placeholder(R.drawable.ic_placeholder).into(imgOtherUser)
        }

        chatAdapter = ChatAdapter(messages, myUserId)
        recyclerMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerMessages.adapter = chatAdapter

        findViewById<ImageView>(R.id.backButton).setOnClickListener { finish() }

        viewModel.messages.observe(this) { list ->
            android.util.Log.d("ChatDebug", "messages received: ${list.size}, myUserId=$myUserId")
            list.forEach { android.util.Log.d("ChatDebug", "  msg: ${it.message_text} sender=${it.sender_id}") }
            val wasAtBottom = !recyclerMessages.canScrollVertically(1)
            messages.clear()
            messages.addAll(list)
            chatAdapter.notifyDataSetChanged()
            if (list.isNotEmpty()) {
                recyclerMessages.scrollToPosition(list.size - 1)
            }
        }

        btnSend.setOnClickListener {
            val text = editMessage.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "Type a message first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            editMessage.text.clear()
            viewModel.sendMessage(myUserId, otherUserId, text = text)
        }

        viewModel.loadMessages(myUserId, otherUserId)
        viewModel.markRead(myUserId, otherUserId)
        viewModel.startPolling(myUserId, otherUserId)
    }
}