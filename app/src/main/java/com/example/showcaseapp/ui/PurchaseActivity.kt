package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.OrderAdapter
import com.example.showcaseapp.data.Order
import com.example.showcaseapp.viewmodel.OrderViewModel
import com.example.showcaseapp.viewmodel.ReviewViewModel

class PurchaseActivity : AppCompatActivity() {

    private val viewModel: OrderViewModel by viewModels()
    private val reviewViewModel: ReviewViewModel by viewModels()

    private lateinit var recyclerPurchases: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var adapter: OrderAdapter

    private var pendingConfirmOrder: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase)

        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)

        recyclerPurchases = findViewById(R.id.recyclerPurchases)
        emptyState        = findViewById(R.id.emptyState)

        adapter = OrderAdapter(
            mutableListOf(),
            isBuying = true,
            onConfirmReceived = { order ->
                Log.d("RatingDebug", "Confirm tapped — request_id=${order.request_id} seller_id=${order.seller_id} seller_name=${order.seller_name}")
                pendingConfirmOrder = order
                viewModel.confirmReceived(userId, order.request_id)
            },
            onMarkShipped = {},
            onAccept      = {},
            onDecline     = {},
            onPlaceOrder  = { order ->
                val intent = Intent(this, OrderSummaryActivity::class.java).apply {
                    putExtra(OrderSummaryActivity.EXTRA_REQUEST_ID, order.request_id)
                    putExtra(OrderSummaryActivity.EXTRA_TITLE,      order.title)
                    putExtra(OrderSummaryActivity.EXTRA_PRICE,      order.price ?: 0.0)
                    putExtra(OrderSummaryActivity.EXTRA_IMAGE,      order.image_url)
                    putExtra(OrderSummaryActivity.EXTRA_SELLER,     order.seller_name ?: order.other_party_username)
                    putExtra(OrderSummaryActivity.EXTRA_STOCK,      99) // stock already reserved
                    putExtra(OrderSummaryActivity.EXTRA_QUANTITY,   order.quantity)
                }
                startActivity(intent)
            }
        )

        recyclerPurchases.layoutManager = LinearLayoutManager(this)
        recyclerPurchases.adapter = adapter

        viewModel.orders.observe(this) { list ->
            Log.d("RatingDebug", "Orders loaded: ${list.size} — statuses: ${list.map { it.status }}")
            adapter.setData(list)
            emptyState.visibility        = if (list.isEmpty()) View.VISIBLE else View.GONE
            recyclerPurchases.visibility = if (list.isEmpty()) View.GONE   else View.VISIBLE
        }

        viewModel.confirmResult.observe(this) { (success, message, transactionId) ->
            Log.d("RatingDebug", "confirmResult: success=$success message=$message transactionId=$transactionId")
            Log.d("RatingDebug", "pendingOrder: request_id=${pendingConfirmOrder?.request_id} seller_id=${pendingConfirmOrder?.seller_id} seller_name=${pendingConfirmOrder?.seller_name}")

            Toast.makeText(this, message.ifEmpty { if (success) "Done!" else "Failed" }, Toast.LENGTH_SHORT).show()

            if (success) {
                viewModel.loadOrders(userId, "buying", "all")

                val confirmedOrder = pendingConfirmOrder
                pendingConfirmOrder = null

                Log.d("RatingDebug", "confirmedOrder null? ${confirmedOrder == null} transactionId=$transactionId")

                if (confirmedOrder != null && transactionId > 0) {
                    val reviewedUserId = confirmedOrder.seller_id ?: 0
                    val reviewedName   = confirmedOrder.seller_name
                        ?: confirmedOrder.other_party_username.ifEmpty { "Seller" }

                    Log.d("RatingDebug", "About to checkReviewed: transactionId=$transactionId reviewedUserId=$reviewedUserId reviewedName=$reviewedName")

                    reviewViewModel.checkReviewed(
                        transactionId  = transactionId,
                        reviewerId     = userId,
                        reviewedUserId = reviewedUserId
                    ) { alreadyReviewed ->
                        Log.d("RatingDebug", "alreadyReviewed=$alreadyReviewed reviewedUserId=$reviewedUserId")
                        if (!alreadyReviewed && reviewedUserId > 0) {
                            Log.d("RatingDebug", "Showing rating dialog!")
                            recyclerPurchases.postDelayed({
                                RatingDialogHelper.show(
                                    context          = this,
                                    reviewViewModel  = reviewViewModel,
                                    transactionId    = transactionId,
                                    reviewerId       = userId,
                                    reviewedUserId   = reviewedUserId,
                                    reviewedUserName = reviewedName,
                                    transactionType  = "buy"
                                ) { viewModel.loadOrders(userId, "buying", "active") }
                            }, 400)
                        }
                    }
                } else {
                    Log.d("RatingDebug", "Skipping rating — confirmedOrder null or transactionId=0")
                }
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            if (!error.isNullOrEmpty()) {
                Log.e("RatingDebug", "VM error: $error")
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        viewModel.loadOrders(userId, "buying", "active")
    }

    override fun onResume() {
        super.onResume()
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        viewModel.loadOrders(userId, "buying", "active")
    }
}