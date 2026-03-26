package com.example.showcaseapp.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.viewmodel.OrderViewModel
import com.google.android.material.button.MaterialButton

class OrderSummaryActivity : AppCompatActivity() {

    private val viewModel: OrderViewModel by viewModels()

    private var quantity    = 1
    private var maxStock    = 99
    private var basePrice   = 0.0
    private val shippingFee = 60.0

    companion object {
        const val EXTRA_REQUEST_ID = "request_id"
        const val EXTRA_TITLE      = "title"
        const val EXTRA_PRICE      = "price"
        const val EXTRA_IMAGE      = "image"
        const val EXTRA_SELLER     = "seller"
        const val EXTRA_STOCK      = "stock"
        const val EXTRA_QUANTITY   = "quantity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_summary)

        val requestId = intent.getIntExtra(EXTRA_REQUEST_ID, 0)
        val title     = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val price     = intent.getDoubleExtra(EXTRA_PRICE, 0.0)
        val imageUrl  = intent.getStringExtra(EXTRA_IMAGE) ?: ""
        val seller    = intent.getStringExtra(EXTRA_SELLER) ?: ""
        val stockRaw  = intent.getIntExtra(EXTRA_STOCK, 99)
        val initQty   = intent.getIntExtra(EXTRA_QUANTITY, 1)

        basePrice = price
        maxStock  = if (stockRaw <= 0) 99 else stockRaw
        quantity  = if (initQty in 1..maxStock) initQty else 1

        val prefs        = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId       = prefs.getInt("user_id", 0)
        val fullName     = prefs.getString("full_name", "") ?: ""
        val savedPhone   = prefs.getString("phone", "") ?: ""
        val savedAddress = prefs.getString("address", "") ?: ""

        val imgProduct  = findViewById<ImageView>(R.id.imgProduct)
        val tvTitle     = findViewById<TextView>(R.id.tvProductTitle)
        val tvSeller    = findViewById<TextView>(R.id.tvSellerName)
        val tvPrice     = findViewById<TextView>(R.id.tvProductPrice)
        val tvItemPrice = findViewById<TextView>(R.id.tvItemPrice)
        val tvTotal     = findViewById<TextView>(R.id.tvTotal)
        val tvRecipient = findViewById<TextView>(R.id.tvRecipient)
        val editPhone   = findViewById<EditText>(R.id.editPhone)
        val editAddress = findViewById<EditText>(R.id.editAddress)
        val btnConfirm  = findViewById<MaterialButton>(R.id.btnConfirmOrder)
        val tvQuantity  = findViewById<TextView>(R.id.tvQuantity)
        val btnIncrease = findViewById<CardView>(R.id.btnIncrease)
        val btnDecrease = findViewById<CardView>(R.id.btnDecrease)

        Glide.with(this).load(imageUrl).centerCrop()
            .placeholder(R.drawable.rounded_background)
            .error(R.drawable.ic_placeholder).into(imgProduct)

        tvTitle.text     = title
        tvSeller.text    = "SELLER: ${seller.uppercase()}"
        tvPrice.text     = "₱${"%.0f".format(price)}"
        tvRecipient.text = fullName

        if (savedPhone.isNotEmpty()) editPhone.setText(savedPhone)
        if (savedAddress.isNotEmpty()) editAddress.setText(savedAddress)

        fun updateTotals() {
            val subtotal = basePrice * quantity
            val total    = subtotal + shippingFee
            tvItemPrice.text = "₱${"%.0f".format(subtotal)}"
            tvTotal.text     = "₱${"%.0f".format(total)}"
            tvQuantity.text  = quantity.toString()
        }
        updateTotals()

        btnIncrease.setOnClickListener {
            if (quantity < maxStock) {
                quantity++
                updateTotals()
            } else {
                Toast.makeText(this, "Maximum stock is $maxStock", Toast.LENGTH_SHORT).show()
            }
        }

        btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateTotals()
            }
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        viewModel.isLoading.observe(this) { isLoading ->
            btnConfirm.isEnabled = !isLoading
            btnConfirm.text = if (isLoading) "Placing Order..." else "🛒  PLACE ORDER (COD)"
        }

        viewModel.placeOrderResult.observe(this) { (success, message) ->
            if (success) {
                prefs.edit()
                    .putString("phone",   editPhone.text.toString().trim())
                    .putString("address", editAddress.text.toString().trim())
                    .apply()
                Toast.makeText(this, "✅ Order placed successfully!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }

        btnConfirm.setOnClickListener {
            val phone   = editPhone.text.toString().trim()
            val address = editAddress.text.toString().trim()

            when {
                phone.isEmpty()   -> { editPhone.error   = "Phone is required";   editPhone.requestFocus();   return@setOnClickListener }
                address.isEmpty() -> { editAddress.error = "Address is required"; editAddress.requestFocus(); return@setOnClickListener }
                userId == 0       -> { Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();  return@setOnClickListener }
                requestId == 0    -> { Toast.makeText(this, "Invalid request",    Toast.LENGTH_SHORT).show();  return@setOnClickListener }
            }

            if (quantity > 1) {
                AlertDialog.Builder(this)
                    .setTitle("Confirm quantity")
                    .setMessage("You are about to order $quantity items.\n\nContinue?")
                    .setPositiveButton("Yes") { _, _ ->
                        viewModel.placeOrder(userId, requestId, address, phone, quantity)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            } else {
                viewModel.placeOrder(userId, requestId, address, phone, quantity)
            }
        }
    }
}