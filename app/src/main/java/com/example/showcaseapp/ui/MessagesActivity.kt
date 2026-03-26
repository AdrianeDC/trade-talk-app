package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.ConversationAdapter
import com.example.showcaseapp.data.Conversation
import com.example.showcaseapp.viewmodel.MessagesViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MessagesActivity : AppCompatActivity() {

    private val viewModel: MessagesViewModel by viewModels()
    private lateinit var recyclerConversations: RecyclerView
    private lateinit var emptyState: LinearLayout
    private val conversations = mutableListOf<Conversation>()
    private lateinit var adapter: ConversationAdapter
    private var pollingJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)

        recyclerConversations = findViewById(R.id.recyclerConversations)
        emptyState = findViewById(R.id.emptyState)

        adapter = ConversationAdapter(conversations) { conversation ->
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("other_user_id", conversation.other_user_id)
                putExtra("other_user_name", conversation.other_username)
                putExtra("other_user_pic", conversation.other_avatar ?: "")
            }
            startActivity(intent)
        }

        recyclerConversations.layoutManager = LinearLayoutManager(this)
        recyclerConversations.adapter = adapter

        findViewById<ImageView>(R.id.backButton).setOnClickListener { finish() }

        viewModel.conversations.observe(this) { list ->
            android.util.Log.d("ChatDebug", "observer fired, list size=${list.size}")
            conversations.clear()
            conversations.addAll(list)
            adapter.notifyDataSetChanged()
            findViewById<TextView>(R.id.tvConversationCount).text =
                "${list.size} conversation${if (list.size != 1) "s" else ""}"
            emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            recyclerConversations.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        viewModel.loadConversations(userId)
        pollingJob = lifecycleScope.launch {
            while (true) {
                delay(5000)
                viewModel.loadConversations(userId)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        pollingJob?.cancel()
    }
}