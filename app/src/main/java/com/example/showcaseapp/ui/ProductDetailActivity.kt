package com.example.showcaseapp.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.viewmodel.ReviewViewModel
import com.example.showcaseapp.viewmodel.TradeViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class ProductDetailActivity : AppCompatActivity() {

    private val reviewViewModel: ReviewViewModel by viewModels()
    private val tradeViewModel: TradeViewModel by viewModels()

    companion object {
        const val EXTRA_PRODUCT_ID           = "product_id"
        const val EXTRA_PRODUCT_TITLE        = "product_title"
        const val EXTRA_PRODUCT_DESC         = "product_desc"
        const val EXTRA_PRODUCT_PRICE        = "product_price"
        const val EXTRA_PRODUCT_CATEGORY     = "product_category"
        const val EXTRA_PRODUCT_IMAGE        = "product_image"
        const val EXTRA_PRODUCT_SELLER       = "product_seller"
        const val EXTRA_PRODUCT_FOR_SALE     = "product_for_sale"
        const val EXTRA_PRODUCT_SELLER_ID    = "product_seller_id"
        const val EXTRA_PRODUCT_PURPOSE      = "product_purpose"
        const val EXTRA_PRODUCT_AVAILABILITY = "product_availability"
        const val EXTRA_PRODUCT_LOCATION     = "product_location"
        const val EXTRA_PRODUCT_STOCK        = "product_stock"
        const val EXTRA_PRODUCT_SELLER_PIC   = "product_seller_pic"

        fun start(context: Context, product: Product) {
            val intent = Intent(context, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_PRODUCT_ID,           product.listing_id)
                putExtra(EXTRA_PRODUCT_TITLE,        product.title)
                putExtra(EXTRA_PRODUCT_DESC,         product.description)
                putExtra(EXTRA_PRODUCT_PRICE,        product.price)
                putExtra(EXTRA_PRODUCT_CATEGORY,     product.category_name ?: "")
                putExtra(EXTRA_PRODUCT_IMAGE,        product.image_url)
                putExtra(EXTRA_PRODUCT_SELLER,       product.full_name ?: product.username)
                putExtra(EXTRA_PRODUCT_FOR_SALE,     product.isForSale())
                putExtra(EXTRA_PRODUCT_SELLER_ID,    product.user_id)
                putExtra(EXTRA_PRODUCT_PURPOSE,      product.purpose ?: "sell")
                putExtra(EXTRA_PRODUCT_AVAILABILITY, product.availability ?: "available")
                putExtra(EXTRA_PRODUCT_LOCATION,     product.location_name ?: "")
                putExtra(EXTRA_PRODUCT_STOCK,        product.stock ?: 0)
                putExtra(EXTRA_PRODUCT_SELLER_PIC,   product.profile_picture_url ?: "")
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val listingId    = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)
        val title        = intent.getStringExtra(EXTRA_PRODUCT_TITLE) ?: ""
        val desc         = intent.getStringExtra(EXTRA_PRODUCT_DESC) ?: "No description provided."
        val price        = intent.getDoubleExtra(EXTRA_PRODUCT_PRICE, 0.0)
        val categoryName = intent.getStringExtra(EXTRA_PRODUCT_CATEGORY) ?: ""
        val imageUrl     = intent.getStringExtra(EXTRA_PRODUCT_IMAGE) ?: ""
        val seller       = intent.getStringExtra(EXTRA_PRODUCT_SELLER) ?: "Unknown Seller"
        val isForSale    = intent.getBooleanExtra(EXTRA_PRODUCT_FOR_SALE, false)
        val sellerId     = intent.getIntExtra(EXTRA_PRODUCT_SELLER_ID, 0)
        val purpose      = intent.getStringExtra(EXTRA_PRODUCT_PURPOSE) ?: "sell"
        val availability = intent.getStringExtra(EXTRA_PRODUCT_AVAILABILITY) ?: "available"
        val locationName = intent.getStringExtra(EXTRA_PRODUCT_LOCATION) ?: ""
        val stock        = intent.getIntExtra(EXTRA_PRODUCT_STOCK, 0)
        val sellerPic    = intent.getStringExtra(EXTRA_PRODUCT_SELLER_PIC) ?: ""

        val productImage       = findViewById<ImageView>(R.id.productDetailImage)
        val productTitle       = findViewById<TextView>(R.id.productDetailTitle)
        val productPrice       = findViewById<TextView>(R.id.productDetailPrice)
        val productDesc        = findViewById<TextView>(R.id.productDetailDesc)
        val productCategory    = findViewById<Chip>(R.id.productDetailCategory)
        val sellerName         = findViewById<TextView>(R.id.productDetailSeller)
        val tvSellerRating     = findViewById<TextView>(R.id.tvSellerRating)
        val sellerProfileImage = findViewById<ImageView>(R.id.sellerProfileImage)
        val btnChat            = findViewById<MaterialButton>(R.id.btnChat)
        val btnBuy             = findViewById<MaterialButton>(R.id.btnBuy)
        val statusBadge        = findViewById<TextView>(R.id.statusBadge)
        val btnBack            = findViewById<ImageView>(R.id.btnBack)
        val stockText          = findViewById<TextView>(R.id.tvProductStock)

        Log.d("ProductDetail", "sellerPic=$sellerPic sellerId=$sellerId")

        findViewById<TextView?>(R.id.tvProductLocation)?.apply {
            if (locationName.isNotEmpty()) {
                visibility = View.VISIBLE
                text = "📍 $locationName"
            } else {
                visibility = View.GONE
            }
        }

        Glide.with(this).load(imageUrl).centerCrop()
            .placeholder(R.drawable.rounded_background)
            .error(R.drawable.ic_placeholder).into(productImage)

        Glide.with(this).load(sellerPic).circleCrop()
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder).into(sellerProfileImage)

        productTitle.text    = title
        productDesc.text     = desc
        productCategory.text = categoryName
        sellerName.text      = seller

        fun updateSellerRatingText() {
            val avg   = reviewViewModel.avgRating.value ?: 0f
            val total = reviewViewModel.totalReviews.value ?: 0
            tvSellerRating.text = "⭐ ${String.format("%.1f", avg)} ($total)"
        }
        reviewViewModel.avgRating.observe(this) { updateSellerRatingText() }
        reviewViewModel.totalReviews.observe(this) { updateSellerRatingText() }
        if (sellerId > 0) reviewViewModel.loadUserReviews(sellerId)
        else tvSellerRating.text = "⭐ 0.0 (0)"

        when {
            purpose == "showcase" -> stockText.visibility = View.GONE
            stock <= 0  -> { stockText.visibility = View.VISIBLE; stockText.text = "Out of stock" }
            stock == 1  -> { stockText.visibility = View.VISIBLE; stockText.text = "Only 1 left" }
            else        -> { stockText.visibility = View.VISIBLE; stockText.text = "Stock: $stock available" }
        }

        when {
            purpose == "showcase" -> {
                statusBadge.text = "Showcase Only"
                statusBadge.setBackgroundResource(R.drawable.badge_showcase)
                productPrice.text = "Not for sale"
                btnBuy.visibility = View.GONE
            }
            availability == "sold" || stock <= 0 -> {
                statusBadge.text = "Sold Out"
                statusBadge.setBackgroundResource(R.drawable.rounded_background)
                productPrice.text = "₱ ${"%.2f".format(price)}"
                btnBuy.visibility = View.GONE
            }
            availability == "traded" -> {
                statusBadge.text = "Traded"
                statusBadge.setBackgroundResource(R.drawable.rounded_background)
                productPrice.text = "₱ ${"%.2f".format(price)}"
                btnBuy.visibility = View.GONE
            }
            availability == "archived" -> {
                statusBadge.text = "Archived"
                statusBadge.setBackgroundResource(R.drawable.rounded_background)
                productPrice.text = "₱ ${"%.2f".format(price)}"
                btnBuy.visibility = View.GONE
            }
            isForSale -> {
                statusBadge.text = "For Sale"
                statusBadge.setBackgroundResource(R.drawable.badge_for_sale)
                productPrice.text = "₱ ${"%.2f".format(price)}"
                btnBuy.visibility = View.VISIBLE
            }
            else -> {
                statusBadge.text = "Showcase Only"
                statusBadge.setBackgroundResource(R.drawable.badge_showcase)
                productPrice.text = "Not for sale"
                btnBuy.visibility = View.GONE
            }
        }

        btnBack.setOnClickListener { finish() }

        btnChat.setOnClickListener {
            showChatOptionsBottomSheet(
                listingId    = listingId,
                productTitle = title,
                productPrice = price,
                productImage = imageUrl,
                seller       = seller,
                sellerId     = sellerId,
                purpose      = purpose,
                availability = availability,
                stock        = stock
            )
        }

        // ── BUY: Send request first, place order after acceptance ──
        btnBuy.setOnClickListener {
            if (stock <= 0) {
                Toast.makeText(this, "This item is out of stock", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val prefs    = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val myUserId = prefs.getInt("user_id", 0)
            if (myUserId == sellerId) {
                Toast.makeText(this, "This is your own listing!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Send Buy Request")
                .setMessage("Send a buy request to the seller for \"$title\"?\n\nYou can place your COD order after the seller accepts.")
                .setPositiveButton("Send Request") { _, _ ->
                    tradeViewModel.sendBuyRequest(buyerId = myUserId, listingId = listingId)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Observe buy request result
        tradeViewModel.sendState.observe(this) { state ->
            if (state.message.isEmpty()) return@observe
            Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
            if (state.success) {
                // Go to Purchase screen to wait for seller acceptance
                startActivity(Intent(this, PurchaseActivity::class.java))
            }
        }
    }

    private fun showChatOptionsBottomSheet(
        listingId: Int, productTitle: String, productPrice: Double,
        productImage: String, seller: String, sellerId: Int,
        purpose: String, availability: String, stock: Int
    ) {
        val dialog = BottomSheetDialog(this)
        val view   = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_chat_options, null)
        dialog.setContentView(view)

        view.findViewById<LinearLayout>(R.id.optionSendMessage).setOnClickListener {
            dialog.dismiss()
            val prefs    = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val myUserId = prefs.getInt("user_id", 0)
            if (myUserId == sellerId) {
                Toast.makeText(this, "This is your own listing!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("other_user_id",   sellerId)
                putExtra("other_user_name", seller)
                putExtra("other_user_pic",  "")
                putExtra("listing_id",      listingId)
                putExtra("listing_title",   productTitle)
            }
            startActivity(intent)
        }

        val optionRequestTrade = view.findViewById<LinearLayout>(R.id.optionRequestTrade)
        if (purpose == "sell" && availability == "available" && stock > 0) {
            optionRequestTrade.visibility = View.VISIBLE
            optionRequestTrade.setOnClickListener {
                dialog.dismiss()
                val intent = Intent(this, TradeRequestActivity::class.java).apply {
                    putExtra(TradeRequestActivity.EXTRA_THEIR_LISTING_ID,    listingId)
                    putExtra(TradeRequestActivity.EXTRA_THEIR_PRODUCT_TITLE, productTitle)
                    putExtra(TradeRequestActivity.EXTRA_THEIR_PRODUCT_PRICE, productPrice)
                    putExtra(TradeRequestActivity.EXTRA_THEIR_PRODUCT_IMAGE, productImage)
                    putExtra(TradeRequestActivity.EXTRA_THEIR_SELLER_NAME,   seller)
                    putExtra(TradeRequestActivity.EXTRA_RECEIVER_ID,         sellerId)
                }
                startActivity(intent)
            }
        } else {
            optionRequestTrade.visibility = View.GONE
        }

        dialog.show()
    }
}