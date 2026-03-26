package com.example.showcaseapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.viewmodel.AddProductViewModel
import com.example.showcaseapp.viewmodel.HomeViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AddProductActivity : AppCompatActivity() {

    private val viewModel: AddProductViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()

    private lateinit var productImage: ImageView
    private lateinit var editTitle: EditText
    private lateinit var editDescription: EditText
    private lateinit var editPrice: EditText
    private lateinit var editStock: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerLocation: Spinner
    private lateinit var rgPurpose: RadioGroup
    private lateinit var rbSell: RadioButton
    private lateinit var rbShowcase: RadioButton
    private lateinit var btnSaveProduct: Button
    private lateinit var btnCancel: Button
    private lateinit var tvImageHint: TextView
    private lateinit var priceLayout: View
    private lateinit var stockLayout: View

    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        setupViews()
        setupObservers()
        setupListeners()

        homeViewModel.loadCategories()
        homeViewModel.loadLocations()

        // Pre-select purpose if launched from btnAddShowcase
        val defaultPurpose = intent.getStringExtra("default_purpose")
        if (defaultPurpose == "showcase") {
            rbShowcase.isChecked = true
            priceLayout.visibility = View.GONE
            stockLayout.visibility = View.GONE
        }
    }

    private fun setupViews() {
        productImage    = findViewById(R.id.productImage)
        editTitle       = findViewById(R.id.editTitle)
        editDescription = findViewById(R.id.editDescription)
        editPrice       = findViewById(R.id.editPrice)
        editStock       = findViewById(R.id.editStock)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerLocation = findViewById(R.id.spinnerLocation)
        rgPurpose       = findViewById(R.id.rgPurpose)
        rbSell          = findViewById(R.id.rbSell)
        rbShowcase      = findViewById(R.id.rbShowcase)
        btnSaveProduct  = findViewById(R.id.btnSaveProduct)
        btnCancel       = findViewById(R.id.btnCancel)
        tvImageHint     = findViewById(R.id.tvImageHint)
        priceLayout     = findViewById(R.id.priceLayout)
        stockLayout     = findViewById(R.id.stockLayout)
    }

    private fun setupObservers() {
        homeViewModel.categories.observe(this) { categories ->
            val names = mutableListOf("Select Category").also {
                it.addAll(categories.map { c -> c.category_name })
            }
            spinnerCategory.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_item, names
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        }

        homeViewModel.locations.observe(this) { locations ->
            val names = mutableListOf("Select Location").also {
                it.addAll(locations.map { l -> l.location_name })
            }
            spinnerLocation.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_item, names
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            btnSaveProduct.isEnabled = !isLoading
            btnSaveProduct.text = if (isLoading) "Uploading..." else "Post Listing"
        }

        viewModel.addProductState.observe(this) { state ->
            if (state.success) {
                Toast.makeText(this, "✅ Listing submitted for approval!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ProfileActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                })
                finish()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupListeners() {
        productImage.setOnClickListener { openGallery() }
        btnSaveProduct.setOnClickListener { saveListing() }
        btnCancel.setOnClickListener { finish() }

        // ✅ Show price + stock for sell, hide both for showcase
        rgPurpose.setOnCheckedChangeListener { _, checkedId ->
            val isSell = checkedId == R.id.rbSell
            priceLayout.visibility = if (isSell) View.VISIBLE else View.GONE
            stockLayout.visibility = if (isSell) View.VISIBLE else View.GONE
            if (!isSell) {
                editPrice.text?.clear()
                editStock.text?.clear()
            }
        }
    }

    private fun openGallery() {
        startActivityForResult(
            Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI),
            PICK_IMAGE_REQUEST
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.data
            Glide.with(this).load(selectedImageUri).centerCrop().into(productImage)
            tvImageHint.visibility = View.GONE
        }
    }

    private fun saveListing() {
        val title       = editTitle.text.toString().trim()
        val description = editDescription.text.toString().trim()
        val priceText   = editPrice.text.toString().trim()
        val stockText   = editStock.text.toString().trim()
        val purpose     = if (rbShowcase.isChecked) "showcase" else "sell"
        val categoryPos = spinnerCategory.selectedItemPosition
        val locationPos = spinnerLocation.selectedItemPosition

        when {
            title.isEmpty() -> {
                editTitle.error = "Please enter a title"; editTitle.requestFocus(); return
            }
            title.length > 150 -> {
                editTitle.error = "Title too long (max 150 chars)"; editTitle.requestFocus(); return
            }
            description.isEmpty() -> {
                editDescription.error = "Please enter a description"
                editDescription.requestFocus(); return
            }
            purpose == "sell" && priceText.isEmpty() -> {
                editPrice.error = "Please enter a price"; editPrice.requestFocus(); return
            }
            purpose == "sell" && stockText.isEmpty() -> {
                editStock.error = "Please enter quantity"; editStock.requestFocus(); return
            }
            categoryPos == 0 -> {
                Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show(); return
            }
            locationPos == 0 -> {
                Toast.makeText(this, "Please select your location", Toast.LENGTH_SHORT).show(); return
            }
            selectedImageUri == null -> {
                Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show(); return
            }
        }

        val price = if (purpose == "showcase") 0.0 else {
            val p = priceText.toDoubleOrNull()
            if (p == null || p <= 0) {
                editPrice.error = "Price must be greater than ₱0"; editPrice.requestFocus(); return
            }
            p
        }

        val stock = if (purpose == "showcase") 0 else {
            val s = stockText.toIntOrNull()
            if (s == null || s < 1) {
                editStock.error = "Stock must be at least 1"; editStock.requestFocus(); return
            }
            s
        }

        val categoryList = homeViewModel.categories.value ?: emptyList()
        val locationList  = homeViewModel.locations.value  ?: emptyList()
        val selectedCategory = categoryList.getOrNull(categoryPos - 1)
        val selectedLocation = locationList.getOrNull(locationPos - 1)

        if (selectedCategory == null || selectedLocation == null) {
            Toast.makeText(this, "Invalid category or location selection", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs  = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId == 0) { Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show(); return }

        val bytes = contentResolver.openInputStream(selectedImageUri!!)?.readBytes()
        if (bytes == null) { Toast.makeText(this, "Failed to read image", Toast.LENGTH_SHORT).show(); return }

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("user_id",     userId.toString())
        builder.addFormDataPart("title",       title)
        builder.addFormDataPart("description", description)
        builder.addFormDataPart("price",       price.toString())
        builder.addFormDataPart("stock",       stock.toString())
        builder.addFormDataPart("category_id", selectedCategory.category_id.toString())
        builder.addFormDataPart("location_id", selectedLocation.location_id.toString())
        builder.addFormDataPart("purpose",     purpose)
        builder.addFormDataPart(
            "image",
            "listing_${userId}_${System.currentTimeMillis()}.jpg",
            bytes.toRequestBody("image/*".toMediaTypeOrNull())
        )

        viewModel.createProduct(builder.build())
    }
}