package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.TradeRequest
import com.example.showcaseapp.viewmodel.ReviewViewModel
import com.example.showcaseapp.viewmodel.TradeViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout

class TradeInboxActivity : AppCompatActivity() {

    private val viewModel: TradeViewModel by viewModels()
    private val reviewViewModel: ReviewViewModel by viewModels()

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var backIcon: ImageView
    private lateinit var recyclerTrades: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var tvPendingCount: TextView
    private lateinit var tabLayout: TabLayout

    private var currentTab = "received" // "received" or "sent"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trade_inbox)
        setupViews()
        setupObservers()
        loadRequests()
    }

    override fun onResume() {
        super.onResume()
        loadRequests()
    }

    private fun setupViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation)
        backIcon         = findViewById(R.id.backIcon)
        recyclerTrades   = findViewById(R.id.recyclerTrades)
        emptyState       = findViewById(R.id.emptyState)
        tvPendingCount   = findViewById(R.id.tvPendingCount)
        tabLayout        = findViewById(R.id.tabLayout)

        recyclerTrades.layoutManager = LinearLayoutManager(this)
        backIcon.setOnClickListener { finish() }
        bottomNavigation.selectedItemId = R.id.nav_trade

        tabLayout.addTab(tabLayout.newTab().setText("📥 Received"))
        tabLayout.addTab(tabLayout.newTab().setText("📤 Sent"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = if (tab.position == 0) "received" else "sent"
                loadRequests()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home     -> { startActivity(Intent(this, MainActivity::class.java)); finish(); true }
                R.id.nav_discover -> { startActivity(Intent(this, DiscoverActivity::class.java)); finish(); true }
                R.id.nav_trade    -> true
                R.id.nav_messages -> { startActivity(Intent(this, MessagesActivity::class.java)); finish(); true }
                R.id.nav_profile  -> { startActivity(Intent(this, ProfileActivity::class.java)); finish(); true }
                else -> false
            }
        }
    }

    private fun setupObservers() {

        viewModel.receivedRequests.observe(this) { requests ->
            if (currentTab != "received") return@observe
            val tradeOnly = requests.filter { it.request_type == "trade" }
            if (tradeOnly.isEmpty()) {
                emptyState.visibility     = View.VISIBLE
                recyclerTrades.visibility = View.GONE
                tvPendingCount.text       = "No received trade requests"
            } else {
                emptyState.visibility     = View.GONE
                recyclerTrades.visibility = View.VISIBLE
                val pending = tradeOnly.count { it.status == "pending" }
                tvPendingCount.text = "$pending pending trade request${if (pending != 1) "s" else ""}"
                setupAdapter(tradeOnly, isSentTab = false)
            }
        }

        viewModel.sentRequests.observe(this) { requests ->
            if (currentTab != "sent") return@observe
            val tradeOnly = requests.filter { it.request_type == "trade" }
            if (tradeOnly.isEmpty()) {
                emptyState.visibility     = View.VISIBLE
                recyclerTrades.visibility = View.GONE
                tvPendingCount.text       = "No sent trade requests"
            } else {
                emptyState.visibility     = View.GONE
                recyclerTrades.visibility = View.VISIBLE
                val accepted = tradeOnly.count { it.status == "accepted" }
                tvPendingCount.text = "$accepted active trade${if (accepted != 1) "s" else ""}"
                setupAdapter(tradeOnly, isSentTab = true)
            }
        }

        viewModel.respondState.observe(this) { state ->
            if (state.message.isEmpty()) return@observe
            Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
            loadRequests()
        }

        viewModel.markSentState.observe(this) { state ->
            if (state.message.isEmpty()) return@observe
            Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()

            if (state.success && state.message.contains("completed", ignoreCase = true)) {
                val prefs         = getSharedPreferences("app_prefs", MODE_PRIVATE)
                val userId        = prefs.getInt("user_id", 0)
                val transactionId = state.requestId ?: 0
                val otherUserId   = state.otherUserId ?: 0
                val otherUserName = state.otherUserName ?: "Trader"

                if (transactionId > 0 && otherUserId > 0) {
                    reviewViewModel.checkReviewed(
                        transactionId  = transactionId,
                        reviewerId     = userId,
                        reviewedUserId = otherUserId
                    ) { alreadyReviewed ->
                        if (!alreadyReviewed) {
                            RatingDialogHelper.show(
                                context          = this,
                                reviewViewModel  = reviewViewModel,
                                transactionId    = transactionId,
                                reviewerId       = userId,
                                reviewedUserId   = otherUserId,
                                reviewedUserName = otherUserName,
                                transactionType  = "trade"
                            ) { loadRequests() }
                        }
                    }
                }
            }

            loadRequests()
        }
    }

    private fun setupAdapter(requests: List<TradeRequest>, isSentTab: Boolean) {
        val prefs  = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)

        recyclerTrades.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

            inner class TradeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
                val requesterName:         TextView       = view.findViewById(R.id.tvRequesterName)
                val requesterProductImage: ImageView      = view.findViewById(R.id.imgRequesterProduct)
                val requesterProductTitle: TextView       = view.findViewById(R.id.tvRequesterProductTitle)
                val requesterProductPrice: TextView       = view.findViewById(R.id.tvRequesterProductPrice)
                val myProductImage:        ImageView      = view.findViewById(R.id.imgMyProduct)
                val myProductTitle:        TextView       = view.findViewById(R.id.tvMyProductTitle)
                val myProductPrice:        TextView       = view.findViewById(R.id.tvMyProductPrice)
                val message:               TextView       = view.findViewById(R.id.tvTradeMessage)
                val status:                TextView       = view.findViewById(R.id.tvTradeStatus)
                val requestType:           TextView?      = view.findViewById(R.id.tvRequestType)
                val btnAccept:             MaterialButton = view.findViewById(R.id.btnAcceptTrade)
                val btnReject:             MaterialButton = view.findViewById(R.id.btnRejectTrade)
                val layoutPendingButtons:  LinearLayout   = view.findViewById(R.id.layoutPendingButtons)
                val layoutStepper:         LinearLayout   = view.findViewById(R.id.layoutTradeStepper)
                val btnIveSent:            MaterialButton = view.findViewById(R.id.btnIveSentMyItem)
                val tvStepSellerSent:      TextView       = view.findViewById(R.id.tvStepSellerSent)
                val tvStepBuyerSent:       TextView       = view.findViewById(R.id.tvStepBuyerSent)
            }

            override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_trade_request, parent, false)
                return TradeViewHolder(view)
            }

            override fun getItemCount() = requests.size

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val req = requests[position]
                val h   = holder as TradeViewHolder

                h.requesterName.text = req.requester_name ?: "Someone"
                h.requestType?.apply {
                    text       = "🔄 Trade"
                    visibility = View.VISIBLE
                }

                // In sent tab: their item is the listing, my item is the offered listing
                // In received tab: their item is the offered listing, my item is the listing
                if (isSentTab) {
                    h.requesterProductTitle.text = req.listing_title ?: ""
                    h.requesterProductPrice.text = "₱${"%.2f".format(req.listing_price ?: 0.0)}"
                    Glide.with(this@TradeInboxActivity)
                        .load(req.listing_image).centerCrop()
                        .placeholder(R.drawable.ic_placeholder).into(h.requesterProductImage)

                    h.myProductTitle.text = req.offered_listing_title ?: ""
                    h.myProductPrice.text = "₱${"%.2f".format(req.offered_listing_price ?: 0.0)}"
                    Glide.with(this@TradeInboxActivity)
                        .load(req.offered_listing_image).centerCrop()
                        .placeholder(R.drawable.ic_placeholder).into(h.myProductImage)
                } else {
                    h.requesterProductTitle.text = req.offered_listing_title ?: ""
                    h.requesterProductPrice.text = "₱${"%.2f".format(req.offered_listing_price ?: 0.0)}"
                    Glide.with(this@TradeInboxActivity)
                        .load(req.offered_listing_image).centerCrop()
                        .placeholder(R.drawable.ic_placeholder).into(h.requesterProductImage)

                    h.myProductTitle.text = req.listing_title ?: ""
                    h.myProductPrice.text = "₱${"%.2f".format(req.listing_price ?: 0.0)}"
                    Glide.with(this@TradeInboxActivity)
                        .load(req.listing_image).centerCrop()
                        .placeholder(R.drawable.ic_placeholder).into(h.myProductImage)
                }

                if (!req.message.isNullOrEmpty()) {
                    h.message.visibility = View.VISIBLE
                    h.message.text       = "\"${req.message}\""
                } else {
                    h.message.visibility = View.GONE
                }

                h.status.text = req.status.uppercase()
                when (req.status) {
                    "pending"   -> h.status.setBackgroundResource(R.drawable.badge_showcase)
                    "accepted"  -> h.status.setBackgroundResource(R.drawable.badge_for_sale)
                    "declined"  -> h.status.setBackgroundResource(R.drawable.rounded_background)
                    "completed" -> h.status.setBackgroundResource(R.drawable.badge_for_sale)
                    "cancelled" -> h.status.setBackgroundResource(R.drawable.rounded_background)
                    else        -> h.status.setBackgroundResource(R.drawable.rounded_background)
                }

                when (req.status) {
                    "pending" -> {
                        if (isSentTab) {
                            // Buyer can't accept their own request — just show status
                            h.layoutPendingButtons.visibility = View.GONE
                            h.layoutStepper.visibility        = View.GONE
                        } else {
                            h.layoutPendingButtons.visibility = View.VISIBLE
                            h.layoutStepper.visibility        = View.GONE
                            h.btnAccept.setOnClickListener {
                                viewModel.respondToRequest(req, "accepted", userId)
                            }
                            h.btnReject.setOnClickListener {
                                viewModel.respondToRequest(req, "declined", userId)
                            }
                        }
                    }
                    "accepted" -> {
                        h.layoutPendingButtons.visibility = View.GONE
                        h.layoutStepper.visibility        = View.VISIBLE

                        if (isSentTab) {
                            // I am the BUYER — my sent = trade_buyer_sent, their sent = trade_seller_sent
                            val iHaveSent    = (req.trade_buyer_sent  == true)
                            val theyHaveSent = (req.trade_seller_sent == true)

                            h.tvStepSellerSent.text = if (iHaveSent) "✓" else "📦"
                            h.tvStepBuyerSent.text  = if (theyHaveSent) "✓" else "📦"

                            if (iHaveSent) {
                                h.btnIveSent.text      = "✓ Item Sent"
                                h.btnIveSent.isEnabled = false
                                h.btnIveSent.alpha     = 0.5f
                            } else {
                                h.btnIveSent.text      = "✓  I'VE SENT MY ITEM"
                                h.btnIveSent.isEnabled = true
                                h.btnIveSent.alpha     = 1f
                                h.btnIveSent.setOnClickListener {
                                    viewModel.markTradeSent(req, userId)
                                }
                            }
                        } else {
                            // I am the SELLER — my sent = trade_seller_sent, their sent = trade_buyer_sent
                            val iHaveSent    = (req.trade_seller_sent == true)
                            val theyHaveSent = (req.trade_buyer_sent  == true)

                            h.tvStepSellerSent.text = if (iHaveSent) "✓" else "📦"
                            h.tvStepBuyerSent.text  = if (theyHaveSent) "✓" else "📦"

                            if (iHaveSent) {
                                h.btnIveSent.text      = "✓ Item Sent"
                                h.btnIveSent.isEnabled = false
                                h.btnIveSent.alpha     = 0.5f
                            } else {
                                h.btnIveSent.text      = "✓  I'VE SENT MY ITEM"
                                h.btnIveSent.isEnabled = true
                                h.btnIveSent.alpha     = 1f
                                h.btnIveSent.setOnClickListener {
                                    viewModel.markTradeSent(req, userId)
                                }
                            }
                        }
                    }
                    else -> {
                        h.layoutPendingButtons.visibility = View.GONE
                        h.layoutStepper.visibility        = View.GONE
                    }
                }
            }
        }
    }

    private fun loadRequests() {
        val prefs  = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId <= 0) return
        if (currentTab == "received") {
            viewModel.loadReceivedRequests(userId)
        } else {
            viewModel.loadSentRequests(userId)
        }
    }
}