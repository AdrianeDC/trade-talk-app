package com.example.showcaseapp.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.ProfileGridAdapter
import com.example.showcaseapp.repository.AppRepository
import com.example.showcaseapp.viewmodel.NotificationViewModel
import com.example.showcaseapp.viewmodel.ProfileViewModel
import com.example.showcaseapp.viewmodel.ReviewViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileActivity : AppCompatActivity() {

    private val viewModel: ProfileViewModel by viewModels()
    private val notifViewModel: NotificationViewModel by viewModels()
    private val reviewViewModel: ReviewViewModel by viewModels()

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var btnEditProfile: Button
    private lateinit var btnAddPost: Button
    private lateinit var profileImage: ImageView
    private lateinit var userName: TextView
    private lateinit var userAddress: TextView
    private lateinit var userFullAddress: TextView
    private lateinit var recyclerProducts: RecyclerView
    private lateinit var tvNoProducts: TextView
    private lateinit var profileTabs: TabLayout
    private lateinit var notificationBell: ImageView
    private lateinit var tvNotifBadge: TextView

    private lateinit var tvAvgRating: TextView
    private lateinit var tvTotalReviews: TextView
    private lateinit var tvCreditScore: TextView

    private var selectedImageUri: Uri? = null
    private var dialogSelectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1
    private val PICK_IMAGE_DIALOG_REQUEST = 2

    private lateinit var gridAdapter: ProfileGridAdapter
    private var currentTab = 0
    private var dialogProfileImageRef: ImageView? = null

    private var locationNames = mutableListOf("Select Location")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        setupViews()
        setupObservers()
        loadLocationsFromDb()
        loadProfileData()
        setupListeners()

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId > 0) {
            viewModel.loadUserProducts(userId)
            notifViewModel.loadNotifications(userId)
            reviewViewModel.loadUserReviews(userId)
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfileData()
        updateMessageBadge()

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId > 0) {
            viewModel.loadUserProducts(userId)
            notifViewModel.loadNotifications(userId)
            reviewViewModel.loadUserReviews(userId)
        }
    }

    private fun setupViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnAddPost = findViewById(R.id.btnAddPost)
        profileImage = findViewById(R.id.profileImage)
        userName = findViewById(R.id.userName)
        userAddress = findViewById(R.id.userAddress)
        userFullAddress = findViewById(R.id.userFullAddress)
        profileTabs = findViewById(R.id.profileTabs)
        recyclerProducts = findViewById(R.id.recyclerProducts)
        tvNoProducts = findViewById(R.id.tvNoProducts)
        notificationBell = findViewById(R.id.notificationBell)
        tvNotifBadge = findViewById(R.id.tvNotifBadge)

        tvAvgRating = findViewById(R.id.tvAvgRating)
        tvTotalReviews = findViewById(R.id.tvTotalReviews)
        tvCreditScore = findViewById(R.id.tvCreditScore)

        profileTabs.removeAllTabs()
        profileTabs.addTab(profileTabs.newTab().setText("For Sale"))
        profileTabs.addTab(profileTabs.newTab().setText("Showcase"))

        gridAdapter = ProfileGridAdapter(mutableListOf())
        recyclerProducts.layoutManager = GridLayoutManager(this, 3)
        recyclerProducts.adapter = gridAdapter

        bottomNavigation.selectedItemId = R.id.nav_profile
    }

    private fun setupObservers() {
        viewModel.userProducts.observe(this) { products ->
            filterAndShowProducts(products)
        }

        notifViewModel.unreadCount.observe(this) { count ->
            if (count > 0) {
                tvNotifBadge.visibility = View.VISIBLE
                tvNotifBadge.text = if (count > 9) "9+" else count.toString()
            } else {
                tvNotifBadge.visibility = View.GONE
            }
        }

        reviewViewModel.avgRating.observe(this) { avg ->
            tvAvgRating.text = "⭐ ${String.format("%.1f", avg)}"
        }

        reviewViewModel.totalReviews.observe(this) { total ->
            tvTotalReviews.text = "($total reviews)"
        }

        reviewViewModel.creditScore.observe(this) { score ->
            tvCreditScore.text = "Credit: $score"
        }

        viewModel.profileUpdateState.observe(this) { state ->
            if (state.success) {
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()

                if (state.profilePicUrl.isNotEmpty()) {
                    getSharedPreferences("app_prefs", MODE_PRIVATE)
                        .edit()
                        .putString("profile_picture_url", state.profilePicUrl)
                        .apply()

                    Glide.with(this)
                        .load(state.profilePicUrl)
                        .circleCrop()
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_placeholder)
                        .into(profileImage)
                }

                loadProfileData()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun filterAndShowProducts(products: List<com.example.showcaseapp.data.Product>) {
        val filtered = when (currentTab) {
            0 -> products.filter { it.purpose == "sell" }
            1 -> products.filter { it.purpose == "showcase" }
            else -> products
        }

        gridAdapter.setData(filtered)
        tvNoProducts.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        recyclerProducts.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun loadProfileData() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val fullName = prefs.getString("full_name", "User Name") ?: "User Name"
        val username = prefs.getString("username", "username") ?: "username"
        val address = prefs.getString("address", "") ?: ""
        val profilePicUrl = prefs.getString("profile_picture_url", "")

        userName.text = fullName
        userAddress.text = "@$username"

        if (address.isNotEmpty()) {
            userFullAddress.text = address
            userFullAddress.visibility = View.VISIBLE
        } else {
            userFullAddress.visibility = View.GONE
        }

        if (!profilePicUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(profilePicUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(profileImage)
        }
    }

    private fun updateMessageBadge() {
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        if (userId == 0) return

        lifecycleScope.launch {
            try {
                val response = AppRepository().getConversations(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    val unreadCount = response.body()?.conversations?.sumOf { it.unread_count } ?: 0
                    val badge = bottomNavigation.getOrCreateBadge(R.id.nav_messages)
                    if (unreadCount > 0) {
                        badge.isVisible = true
                        badge.number = unreadCount
                    } else {
                        bottomNavigation.removeBadge(R.id.nav_messages)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun setupListeners() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_discover -> {
                    startActivity(Intent(this, DiscoverActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_trade -> {
                    startActivity(Intent(this, TradeInboxActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_messages -> {
                    startActivity(Intent(this, MessagesActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }

        profileImage.setOnClickListener { showImagePickerDialog() }
        btnEditProfile.setOnClickListener { showEditProfileDialog() }
        btnAddPost.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        profileTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = tab.position
                viewModel.userProducts.value?.let { filterAndShowProducts(it) }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        notificationBell.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    private fun loadLocationsFromDb() {
        lifecycleScope.launch {
            try {
                val response = AppRepository().getLocations()
                if (response.isSuccessful && response.body()?.success == true) {
                    val locations = response.body()!!.locations
                    locationNames = mutableListOf("Select Location")
                    locations?.forEach { locationNames.add(it.location_name) }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Choose from Gallery", "Take Photo", "Cancel")
        AlertDialog.Builder(this)
            .setTitle("Change Profile Picture")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> openGallery(PICK_IMAGE_REQUEST)
                    1 -> Toast.makeText(this, "Camera coming soon", Toast.LENGTH_SHORT).show()
                    2 -> dialog.dismiss()
                }
            }
            .show()
    }

    private fun openGallery(requestCode: Int) {
        val intent = Intent(
            Intent.ACTION_PICK,
            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        startActivityForResult(intent, requestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return

        when (requestCode) {
            PICK_IMAGE_REQUEST -> {
                selectedImageUri = data.data
                Glide.with(this).load(selectedImageUri).circleCrop().into(profileImage)
                uploadProfilePicture(selectedImageUri)
            }
            PICK_IMAGE_DIALOG_REQUEST -> {
                dialogSelectedImageUri = data.data
                dialogProfileImageRef?.let {
                    Glide.with(this).load(dialogSelectedImageUri).circleCrop().into(it)
                }
            }
        }
    }

    private fun uploadProfilePicture(uri: Uri?) {
        uri ?: return

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId == 0) return

        val bytes = contentResolver.openInputStream(uri)?.readBytes() ?: return

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("user_id", userId.toString())
        builder.addFormDataPart("first_name", prefs.getString("first_name", "") ?: "")
        builder.addFormDataPart("last_name", prefs.getString("last_name", "") ?: "")
        builder.addFormDataPart("username", prefs.getString("username", "") ?: "")
        builder.addFormDataPart("phone", prefs.getString("phone", "") ?: "")
        builder.addFormDataPart("location", prefs.getString("location", "") ?: "")
        builder.addFormDataPart("address", prefs.getString("address", "") ?: "")
        builder.addFormDataPart(
            "profile_picture",
            "profile_$userId.jpg",
            bytes.toRequestBody("image/*".toMediaTypeOrNull())
        )

        viewModel.updateProfile(builder.build())
    }

    @SuppressLint("SetTextI18n")
    private fun showEditProfileDialog() {
        dialogSelectedImageUri = null
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null)

        val dialogImage = dialogView.findViewById<ImageView>(R.id.dialogProfileImage)
        val editFirstName = dialogView.findViewById<EditText>(R.id.editFirstName)
        val editLastName = dialogView.findViewById<EditText>(R.id.editLastName)
        val editUsername = dialogView.findViewById<EditText>(R.id.editUsername)
        val editPhone = dialogView.findViewById<EditText>(R.id.editPhone)
        val editAddress = dialogView.findViewById<EditText>(R.id.editAddress)
        val spinnerLocation = dialogView.findViewById<Spinner>(R.id.spinnerLocation)

        val errorFirstName = dialogView.findViewById<TextView>(R.id.errorName)
        val errorPhone = dialogView.findViewById<TextView>(R.id.errorPhone)
        val errorUsername = dialogView.findViewById<TextView>(R.id.errorUsername)
        val errorAddress = dialogView.findViewById<TextView>(R.id.errorAddress)
        val errorLocation = dialogView.findViewById<TextView>(R.id.errorLocation)

        dialogProfileImageRef = dialogImage

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locationNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLocation.adapter = adapter

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)

        editFirstName.setText(prefs.getString("first_name", ""))
        editLastName.setText(prefs.getString("last_name", ""))
        editUsername.setText(prefs.getString("username", ""))
        editPhone.setText(prefs.getString("phone", ""))
        editAddress.setText(prefs.getString("address", ""))

        val savedLocation = prefs.getString("location", "") ?: ""
        val locationIndex = locationNames.indexOf(savedLocation)
        if (locationIndex >= 0) spinnerLocation.setSelection(locationIndex)

        val profilePicUrl = prefs.getString("profile_picture_url", "")
        if (!profilePicUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(profilePicUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(dialogImage)
        }

        dialogImage.setOnClickListener { openGallery(PICK_IMAGE_DIALOG_REQUEST) }
        editFirstName.setOnFocusChangeListener { _, _ -> errorFirstName.visibility = View.GONE }
        editUsername.setOnFocusChangeListener { _, _ -> errorUsername.visibility = View.GONE }
        editPhone.setOnFocusChangeListener { _, _ -> errorPhone.visibility = View.GONE }
        editAddress.setOnFocusChangeListener { _, _ -> errorAddress.visibility = View.GONE }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val firstName = editFirstName.text.toString().trim()
                val lastName = editLastName.text.toString().trim()
                val username = editUsername.text.toString().trim()
                val phone = editPhone.text.toString().trim()
                val address = editAddress.text.toString().trim()
                val selectedLocation = spinnerLocation.selectedItem.toString()

                var hasError = false

                if (firstName.isEmpty()) {
                    errorFirstName.text = "First name is required"
                    errorFirstName.visibility = View.VISIBLE
                    hasError = true
                } else if (!firstName.matches(Regex("^[a-zA-Z][a-zA-Z .'-]*$"))) {
                    errorFirstName.text = "Letters, spaces, dashes and dots only"
                    errorFirstName.visibility = View.VISIBLE
                    hasError = true
                }

                if (username.isEmpty()) {
                    errorUsername.text = "Username is required"
                    errorUsername.visibility = View.VISIBLE
                    hasError = true
                } else if (username.length < 4 || username.length > 50) {
                    errorUsername.text = "Username must be 4–50 characters"
                    errorUsername.visibility = View.VISIBLE
                    hasError = true
                } else if (!username.matches(Regex("^[a-zA-Z0-9_]+$"))) {
                    errorUsername.text = "Only letters, numbers and _ allowed"
                    errorUsername.visibility = View.VISIBLE
                    hasError = true
                }

                if (phone.isNotEmpty() && !phone.matches(Regex("^09\\d{9}$|^\\+639\\d{9}$"))) {
                    errorPhone.text = "Enter a valid phone number"
                    errorPhone.visibility = View.VISIBLE
                    hasError = true
                }

                if (address.isNotEmpty()) {
                    val parts = address.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val hasInvalidChars = !address.matches(Regex("^[a-zA-Z0-9\\s,.'#\\-]+$"))
                    val isAllNumbers = address.replace(",", "").replace(" ", "").all { it.isDigit() }
                    val tooShort = parts.any { it.length < 2 }

                    when {
                        hasInvalidChars -> {
                            errorAddress.text = "Address contains invalid characters"
                            errorAddress.visibility = View.VISIBLE
                            hasError = true
                        }
                        isAllNumbers -> {
                            errorAddress.text = "Enter a valid address"
                            errorAddress.visibility = View.VISIBLE
                            hasError = true
                        }
                        parts.size < 2 -> {
                            errorAddress.text = "Include Barangay and City separated by comma"
                            errorAddress.visibility = View.VISIBLE
                            hasError = true
                        }
                        tooShort -> {
                            errorAddress.text = "Each part of the address is too short"
                            errorAddress.visibility = View.VISIBLE
                            hasError = true
                        }
                    }
                }

                if (selectedLocation == "Select Location") {
                    errorLocation.text = "Please select your location"
                    errorLocation.visibility = View.VISIBLE
                    hasError = true
                }

                if (hasError) return@setOnClickListener

                val fullName = "$firstName $lastName".trim()
                userName.text = fullName
                userAddress.text = "@$username"
                userFullAddress.apply {
                    if (address.isNotEmpty()) {
                        text = address
                        visibility = View.VISIBLE
                    } else {
                        visibility = View.GONE
                    }
                }

                prefs.edit()
                    .putString("first_name", firstName)
                    .putString("last_name", lastName)
                    .putString("full_name", fullName)
                    .putString("username", username)
                    .putString("phone", phone)
                    .putString("address", address)
                    .putString("location", selectedLocation)
                    .apply()

                val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                builder.addFormDataPart("user_id", userId.toString())
                builder.addFormDataPart("first_name", firstName)
                builder.addFormDataPart("last_name", lastName)
                builder.addFormDataPart("username", username)
                builder.addFormDataPart("phone", phone)
                builder.addFormDataPart("address", address)
                builder.addFormDataPart("location", selectedLocation)

                dialogSelectedImageUri?.let { uri ->
                    val bytes = contentResolver.openInputStream(uri)?.readBytes()
                    if (bytes != null) {
                        builder.addFormDataPart(
                            "profile_picture",
                            "profile_$userId.jpg",
                            bytes.toRequestBody("image/*".toMediaTypeOrNull())
                        )
                    }
                }

                viewModel.updateProfile(builder.build())
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}