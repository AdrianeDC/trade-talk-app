package com.example.showcaseapp.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.OrderAdapter
import com.example.showcaseapp.viewmodel.OrderViewModel
import com.example.showcaseapp.viewmodel.ReviewViewModel
import com.google.android.material.tabs.TabLayout

class OrderHistoryActivity : AppCompatActivity() {

    private val viewModel: OrderViewModel by viewModels()
    private val reviewViewModel: ReviewViewModel by viewModels()

    private lateinit var recyclerOrders: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var tvEmptySubtitle: TextView
    private lateinit var chipGroup: LinearLayout

    private var currentType   = "buying"
    private var currentStatus = "all"
    private var userId        = 0

    private val statusChips     = mutableListOf<TextView>()
    private val buyingStatuses  = listOf("all", "placed", "accepted", "order_placed", "shipped", "completed")
    private val sellingStatuses = listOf("all", "placed", "accepted", "order_placed", "shipped", "completed", "declined")

    private lateinit var adapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        userId          = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        recyclerOrders  = findViewById(R.id.recyclerOrders)
        emptyState      = findViewById(R.id.emptyState)
        tvEmptySubtitle = findViewById(R.id.tvEmptySubtitle)
        chipGroup       = findViewById(R.id.chipGroup)

        recyclerOrders.layoutManager = LinearLayoutManager(this)
        buildAdapter()

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tabLayout.addTab(tabLayout.newTab().setText("Buying"))
        tabLayout.addTab(tabLayout.newTab().setText("Selling"))
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentType   = if (tab.position == 0) "buying" else "selling"
                currentStatus = "all"
                buildAdapter()
                buildStatusChips()
                loadOrders()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        viewModel.orders.observe(this) { list ->
            adapter.setData(list)
            emptyState.visibility     = if (list.isEmpty()) View.VISIBLE else View.GONE
            recyclerOrders.visibility = if (list.isEmpty()) View.GONE    else View.VISIBLE
        }

        viewModel.acceptResult.observe(this) { (success, message) ->
            if (message.isNotEmpty()) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) loadOrders()
        }

        viewModel.declineResult.observe(this) { (success, message) ->
            if (message.isNotEmpty()) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) loadOrders()
        }

        viewModel.shipResult.observe(this) { (success, message) ->
            if (message.isNotEmpty()) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) loadOrders()
        }

        viewModel.confirmResult.observe(this) { (success, message, _) ->
            if (message.isNotEmpty()) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) loadOrders()
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        buildStatusChips()
        loadOrders()
    }

    private fun buildAdapter() {
        adapter = OrderAdapter(
            mutableListOf(),
            isBuying  = currentType == "buying",
            onConfirmReceived = { order -> viewModel.confirmReceived(userId, order.request_id) },
            onMarkShipped     = { order -> viewModel.shipOrder(userId, order.request_id) },
            onAccept          = { order -> viewModel.acceptOrder(userId, order.request_id) },
            onDecline         = { order -> viewModel.declineOrder(userId, order.request_id) },
            onPlaceOrder      = { order ->
                val intent = Intent(this, OrderSummaryActivity::class.java).apply {
                    putExtra(OrderSummaryActivity.EXTRA_REQUEST_ID, order.request_id)
                    putExtra(OrderSummaryActivity.EXTRA_TITLE,      order.title)
                    putExtra(OrderSummaryActivity.EXTRA_PRICE,      order.price ?: 0.0)
                    putExtra(OrderSummaryActivity.EXTRA_IMAGE,      order.image_url)
                    putExtra(OrderSummaryActivity.EXTRA_SELLER,     order.seller_name ?: order.other_party_username)
                    putExtra(OrderSummaryActivity.EXTRA_STOCK,      99)
                    putExtra(OrderSummaryActivity.EXTRA_QUANTITY,   order.quantity)
                }
                startActivity(intent)
            }
        )
        recyclerOrders.adapter = adapter
    }

    private fun loadOrders() {
        viewModel.loadOrders(userId, currentType, currentStatus)
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun buildStatusChips() {
        chipGroup.removeAllViews()
        statusChips.clear()
        val statuses = if (currentType == "buying") buyingStatuses else sellingStatuses
        statuses.forEach { status ->
            val chip = TextView(this).apply {
                text = when (status) {
                    "order_placed" -> "Order Placed"
                    else -> status.replaceFirstChar { it.uppercase() }
                }
                setPadding(28, 14, 28, 14)
                setOnClickListener {
                    currentStatus = status
                    updateChipSelection()
                    loadOrders()
                }
            }
            statusChips.add(chip)
            chipGroup.addView(chip)
        }
        updateChipSelection()
    }

    private fun updateChipSelection() {
        val statuses = if (currentType == "buying") buyingStatuses else sellingStatuses
        statusChips.forEachIndexed { i, chip ->
            if (statuses[i] == currentStatus) {
                chip.setBackgroundResource(R.drawable.badge_for_sale)
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setBackgroundResource(R.drawable.chip_background)
                chip.setTextColor(ContextCompat.getColor(this, R.color.black))
            }
        }
    }
}