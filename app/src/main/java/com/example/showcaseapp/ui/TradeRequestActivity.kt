package com.example.showcaseapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.TradeItemPickerAdapter
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.viewmodel.ProfileViewModel
import com.example.showcaseapp.viewmodel.TradeViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton

class TradeRequestActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_THEIR_LISTING_ID    = "their_listing_id"
        const val EXTRA_THEIR_PRODUCT_TITLE = "their_product_title"
        const val EXTRA_THEIR_PRODUCT_PRICE = "their_product_price"
        const val EXTRA_THEIR_PRODUCT_IMAGE = "their_product_image"
        const val EXTRA_THEIR_SELLER_NAME   = "their_seller_name"
        const val EXTRA_RECEIVER_ID         = "receiver_id"
    }

    private val profileViewModel: ProfileViewModel by viewModels()
    private val tradeViewModel: TradeViewModel by viewModels()

    private lateinit var theirItemImage:      ImageView
    private lateinit var theirItemTitle:      TextView
    private lateinit var theirItemPrice:      TextView
    private lateinit var theirItemSeller:     TextView
    private lateinit var btnPickItem:         MaterialButton
    private lateinit var cardSelectedItem:    View
    private lateinit var myItemImage:         ImageView
    private lateinit var myItemTitle:         TextView
    private lateinit var myItemPrice:         TextView
    private lateinit var btnChangeItem:       TextView
    private lateinit var editTradeMessage:    EditText
    private lateinit var btnSendTradeRequest: MaterialButton

    private var selectedMyProduct: Product? = null
    private var myProducts = listOf<Product>()
    private var receiverListingId: Int = 0
    private var receiverUserId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trade_request)
        setupViews()
        setupObservers()
        loadTheirItem()
        loadMyProducts()
    }

    private fun setupViews() {
        theirItemImage      = findViewById(R.id.theirItemImage)
        theirItemTitle      = findViewById(R.id.theirItemTitle)
        theirItemPrice      = findViewById(R.id.theirItemPrice)
        theirItemSeller     = findViewById(R.id.theirItemSeller)
        btnPickItem         = findViewById(R.id.btnPickItem)
        cardSelectedItem    = findViewById(R.id.cardSelectedItem)
        myItemImage         = findViewById(R.id.myItemImage)
        myItemTitle         = findViewById(R.id.myItemTitle)
        myItemPrice         = findViewById(R.id.myItemPrice)
        btnChangeItem       = findViewById(R.id.btnChangeItem)
        editTradeMessage    = findViewById(R.id.editTradeMessage)
        btnSendTradeRequest = findViewById(R.id.btnSendTradeRequest)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        btnPickItem.setOnClickListener { showPickItemBottomSheet() }
        btnChangeItem.setOnClickListener { showPickItemBottomSheet() }
        btnSendTradeRequest.setOnClickListener { sendTradeRequest() }
    }

    private fun setupObservers() {
        profileViewModel.userProducts.observe(this) { products ->
            myProducts = products.filter { it.isForSale() }
        }

        tradeViewModel.isLoading.observe(this) { isLoading ->
            btnSendTradeRequest.isEnabled = !isLoading
            btnSendTradeRequest.text = if (isLoading) "Sending..." else "Send Trade Request"
        }

        tradeViewModel.sendState.observe(this) { state ->
            if (state.message.isEmpty()) return@observe
            if (state.success) {
                Toast.makeText(this, "✅ Trade request sent!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadTheirItem() {
        receiverListingId = intent.getIntExtra(EXTRA_THEIR_LISTING_ID, 0)
        receiverUserId    = intent.getIntExtra(EXTRA_RECEIVER_ID, 0)
        val title    = intent.getStringExtra(EXTRA_THEIR_PRODUCT_TITLE) ?: ""
        val price    = intent.getDoubleExtra(EXTRA_THEIR_PRODUCT_PRICE, 0.0)
        val imageUrl = intent.getStringExtra(EXTRA_THEIR_PRODUCT_IMAGE) ?: ""
        val seller   = intent.getStringExtra(EXTRA_THEIR_SELLER_NAME) ?: "Unknown"

        theirItemTitle.text  = title
        theirItemPrice.text  = "₱${"%.2f".format(price)}"
        theirItemSeller.text = "by $seller"

        Glide.with(this).load(imageUrl).centerCrop()
            .placeholder(R.drawable.ic_placeholder).into(theirItemImage)
    }

    private fun loadMyProducts() {
        val prefs  = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId > 0) profileViewModel.loadUserProducts(userId)
    }

    private fun sendTradeRequest() {
        if (selectedMyProduct == null) {
            Toast.makeText(this, "Please pick an item to offer", Toast.LENGTH_SHORT).show()
            return
        }
        if (receiverUserId == 0) {
            Toast.makeText(this, "Cannot identify seller. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }
        if (receiverListingId == 0) {
            Toast.makeText(this, "Cannot identify item. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs    = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val myUserId = prefs.getInt("user_id", 0)
        if (myUserId == 0) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show()
            return
        }

        val myPrice    = selectedMyProduct!!.price
        val theirPrice = intent.getDoubleExtra(EXTRA_THEIR_PRODUCT_PRICE, 0.0)
        val message    = editTradeMessage.text.toString().trim()

        val priceDiff = Math.abs(myPrice - theirPrice)
        val threshold = theirPrice * 0.30

        // ✅ Show warning or proceed
        if (priceDiff > threshold) {
            showPriceMismatchDialog(myPrice, theirPrice, myUserId, message)
        } else {
            proceedSendTradeRequest(myUserId, message)
        }
    }

    private fun showPriceMismatchDialog(
        myPrice: Double,
        theirPrice: Double,
        myUserId: Int,
        message: String
    ) {
        val isMyItemCheaper = myPrice < theirPrice
        val emoji      = if (isMyItemCheaper) "📉" else "📈"
        val title      = if (isMyItemCheaper) "Price Mismatch" else "You Might Overpay"
        val warningMsg = if (isMyItemCheaper)
            "Your item is significantly less valuable. The other party may decline this trade."
        else
            "Your item is worth more than theirs. Make sure this trade is worth it for you."

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_price_warning, null)

        dialogView.findViewById<TextView>(R.id.tvWarningEmoji).text   = emoji
        dialogView.findViewById<TextView>(R.id.tvWarningTitle).text   = title
        dialogView.findViewById<TextView>(R.id.tvWarningMessage).text = warningMsg
        dialogView.findViewById<TextView>(R.id.tvMyPrice).text        = "₱${"%.2f".format(myPrice)}"
        dialogView.findViewById<TextView>(R.id.tvTheirPrice).text     = "₱${"%.2f".format(theirPrice)}"

        val myPriceColor    = if (isMyItemCheaper) 0xFFE53935.toInt() else 0xFF43A047.toInt()
        val theirPriceColor = if (isMyItemCheaper) 0xFF43A047.toInt() else 0xFFE53935.toInt()
        dialogView.findViewById<TextView>(R.id.tvMyPrice).setTextColor(myPriceColor)
        dialogView.findViewById<TextView>(R.id.tvTheirPrice).setTextColor(theirPriceColor)

        // ✅ No themes.xml needed — use this style trick instead
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<MaterialButton>(R.id.btnGoBack).setOnClickListener {
            dialog.dismiss()
        }
        dialogView.findViewById<MaterialButton>(R.id.btnSendAnyway).setOnClickListener {
            dialog.dismiss()
            proceedSendTradeRequest(myUserId, message)
        }

        dialog.show()
    }

    private fun proceedSendTradeRequest(myUserId: Int, message: String) {
        tradeViewModel.sendTradeRequest(
            buyerId          = myUserId,
            listingId        = receiverListingId,
            offeredListingId = selectedMyProduct!!.listing_id,
            message          = message
        )
    }

    private fun showPickItemBottomSheet() {
        if (myProducts.isEmpty()) {
            Toast.makeText(this, "You have no available items to offer. Add some first!", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = BottomSheetDialog(this)
        val view   = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_pick_item, null)
        dialog.setContentView(view)

        view.findViewById<TextView>(R.id.btnClosePickItem).setOnClickListener { dialog.dismiss() }

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerMyItems)
        recycler.layoutManager = GridLayoutManager(this, 2)
        recycler.adapter = TradeItemPickerAdapter(myProducts) { selectedProduct ->
            selectedMyProduct = selectedProduct
            updateSelectedItem(selectedProduct)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun updateSelectedItem(product: Product) {
        cardSelectedItem.visibility = View.VISIBLE
        btnPickItem.visibility      = View.GONE
        myItemTitle.text            = product.title
        myItemPrice.text            = "₱${"%.2f".format(product.price)}"
        Glide.with(this).load(product.image_url).centerCrop()
            .placeholder(R.drawable.ic_placeholder).into(myItemImage)
    }
}