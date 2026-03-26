package com.example.showcaseapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.repository.AppRepository
import com.example.showcaseapp.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class SetupProfileActivity : AppCompatActivity() {

    private val viewModel: ProfileViewModel by viewModels()

    private lateinit var profileImage: ImageView
    private lateinit var editFirstName: EditText
    private lateinit var editLastName: EditText
    private lateinit var editUsername: EditText
    private lateinit var editPhone: EditText
    private lateinit var editAddress: EditText
    private lateinit var spinnerLocation: Spinner
    private lateinit var btnSaveProfile: Button
    private lateinit var btnSkip: TextView

    private lateinit var errorFirstName: TextView
    private lateinit var errorLastName: TextView
    private lateinit var errorUsername: TextView
    private lateinit var errorPhone: TextView
    private lateinit var errorAddress: TextView
    private lateinit var errorLocation: TextView

    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1

    private var locationNames = mutableListOf("Select Location")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup_profile)

        setupViews()
        loadLocationsFromDb()
        setupObservers()
        setupListeners()
    }

    private fun setupViews() {
        profileImage = findViewById(R.id.profileImage)
        editFirstName = findViewById(R.id.editFirstName)
        editLastName = findViewById(R.id.editLastName)
        editUsername = findViewById(R.id.editUsername)
        editPhone = findViewById(R.id.editPhone)
        editAddress = findViewById(R.id.editAddress)
        spinnerLocation = findViewById(R.id.spinnerLocation)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
        btnSkip = findViewById(R.id.btnSkip)

        errorFirstName = findViewById(R.id.errorFirstName)
        errorLastName = findViewById(R.id.errorLastName)
        errorUsername = findViewById(R.id.errorUsername)
        errorPhone = findViewById(R.id.errorPhone)
        errorAddress = findViewById(R.id.errorAddress)
        errorLocation = findViewById(R.id.errorLocation)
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
            } finally {
                setupLocationSpinner()
                loadUserData()
            }
        }
    }

    private fun setupLocationSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locationNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLocation.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            btnSaveProfile.isEnabled = !isLoading
            btnSaveProfile.text = if (isLoading) "Saving..." else "Save Profile"
        }

        viewModel.profileUpdateState.observe(this) { state ->
            if (state.success) {
                val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
                val existingPicUrl = prefs.getString("profile_picture_url", "") ?: ""
                val finalPicUrl = if (state.profilePicUrl.isNotEmpty()) state.profilePicUrl else existingPicUrl
                val fullName = "${editFirstName.text.toString().trim()} ${editLastName.text.toString().trim()}".trim()

                prefs.edit()
                    .putString("first_name", editFirstName.text.toString().trim())
                    .putString("last_name", editLastName.text.toString().trim())
                    .putString("full_name", fullName)
                    .putString("username", editUsername.text.toString().trim())
                    .putString("phone", editPhone.text.toString().trim())
                    .putString("address", editAddress.text.toString().trim())
                    .putString("location", spinnerLocation.selectedItem.toString())
                    .putString("profile_picture_url", finalPicUrl)
                    .putBoolean("profile_completed", true)
                    .apply()

                goToHome()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun loadUserData() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        editFirstName.setText(prefs.getString("first_name", ""))
        editLastName.setText(prefs.getString("last_name", ""))
        editUsername.setText(prefs.getString("username", ""))
        editPhone.setText(prefs.getString("phone", ""))
        editAddress.setText(prefs.getString("address", ""))

        val savedLocation = prefs.getString("location", "") ?: ""
        val index = locationNames.indexOf(savedLocation)
        if (index >= 0) spinnerLocation.setSelection(index)

        val profilePicUrl = prefs.getString("profile_picture_url", "")
        if (!profilePicUrl.isNullOrEmpty()) {
            Glide.with(this).load(profilePicUrl).circleCrop().into(profileImage)
        }
    }

    private fun setupListeners() {
        profileImage.setOnClickListener { openGallery() }
        btnSaveProfile.setOnClickListener { saveProfile() }
        btnSkip.setOnClickListener { goToHome() }

        editFirstName.setOnFocusChangeListener { _, _ -> hideError(errorFirstName) }
        editLastName.setOnFocusChangeListener { _, _ -> hideError(errorLastName) }
        editUsername.setOnFocusChangeListener { _, _ -> hideError(errorUsername) }
        editPhone.setOnFocusChangeListener { _, _ -> hideError(errorPhone) }
        editAddress.setOnFocusChangeListener { _, _ -> hideError(errorAddress) }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.data
            Glide.with(this).load(selectedImageUri).circleCrop().into(profileImage)
        }
    }

    private fun saveProfile() {
        val firstName = editFirstName.text.toString().trim()
        val lastName = editLastName.text.toString().trim()
        val username = editUsername.text.toString().trim()
        val phone = editPhone.text.toString().trim()
        val address = editAddress.text.toString().trim()
        val selectedLocation = spinnerLocation.selectedItem.toString()

        var hasError = false

        if (firstName.isEmpty()) {
            showError(errorFirstName, "First name is required")
            hasError = true
        } else if (!firstName.matches(Regex("^[a-zA-Z][a-zA-Z .'-]*$"))) {
            showError(errorFirstName, "Letters, spaces, dashes and dots only")
            hasError = true
        }

        if (lastName.isEmpty()) {
            showError(errorLastName, "Last name is required")
            hasError = true
        } else if (!lastName.matches(Regex("^[a-zA-Z][a-zA-Z .'-]*$"))) {
            showError(errorLastName, "Letters, spaces, dashes and dots only")
            hasError = true
        }

        if (username.isEmpty()) {
            showError(errorUsername, "Username is required")
            hasError = true
        } else if (username.length < 4 || username.length > 15) {
            showError(errorUsername, "Username must be 4–15 characters")
            hasError = true
        } else if (!username.matches(Regex("^[a-zA-Z0-9_]+$"))) {
            showError(errorUsername, "Only letters, numbers and _ allowed")
            hasError = true
        }

        if (phone.isNotEmpty() && !phone.matches(Regex("^09\\d{9}$|^\\+639\\d{9}$"))) {
            showError(errorPhone, "Enter a valid phone number")
            hasError = true
        }

        if (address.isNotEmpty()) {
            val parts = address.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val hasInvalidChars = !address.matches(Regex("^[a-zA-Z0-9\\s,.'#\\-]+$"))
            val isAllNumbers = address.replace(",", "").replace(" ", "").all { it.isDigit() }
            val tooShort = parts.any { it.length < 2 }

            when {
                hasInvalidChars -> {
                    showError(errorAddress, "Address contains invalid characters")
                    hasError = true
                }
                isAllNumbers -> {
                    showError(errorAddress, "Enter a valid address")
                    hasError = true
                }
                parts.size < 2 -> {
                    showError(errorAddress, "Include at least Barangay and City separated by comma")
                    hasError = true
                }
                tooShort -> {
                    showError(errorAddress, "Each part of the address is too short")
                    hasError = true
                }
            }
        }

        if (selectedLocation == "Select Location") {
            showError(errorLocation, "Please select your location")
            hasError = true
        }

        if (hasError) return

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        if (userId == 0) {
            showError(errorFirstName, "User not found. Please login again.")
            return
        }

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("user_id", userId.toString())
        builder.addFormDataPart("first_name", firstName)
        builder.addFormDataPart("last_name", lastName)
        builder.addFormDataPart("username", username)
        builder.addFormDataPart("phone", phone)
        builder.addFormDataPart("address", address)
        builder.addFormDataPart("location", selectedLocation)

        selectedImageUri?.let { uri ->
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            if (bytes != null) {
                builder.addFormDataPart(
                    "profile_picture",
                    "profile_$userId.jpg",
                    bytes.toRequestBody("image/*".toMediaTypeOrNull())
                )
            }
        }

        viewModel.updateProfile(builder.build())
    }

    private fun showError(errorView: TextView, message: String) {
        errorView.text = message
        errorView.visibility = android.view.View.VISIBLE
    }

    private fun hideError(errorView: TextView) {
        errorView.visibility = android.view.View.GONE
    }

    private fun goToHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}