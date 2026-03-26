package com.example.showcaseapp.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.showcaseapp.R
import com.example.showcaseapp.viewmodel.RegisterViewModel
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {

    private val viewModel: RegisterViewModel by viewModels()

    private lateinit var usernameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var firstNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var registerButton: Button
    private lateinit var loginLink: TextView

    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilLastName: TextInputLayout
    private lateinit var tilFirstName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        bindViews()
        setupFilters()
        setupObservers()
        setupListeners()
    }

    private fun bindViews() {
        usernameInput = findViewById(R.id.usernameInput)
        lastNameInput = findViewById(R.id.lastNameInput)
        firstNameInput = findViewById(R.id.firstNameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput)
        registerButton = findViewById(R.id.registerButton)
        loginLink = findViewById(R.id.loginLink)
        tilUsername = findViewById(R.id.tilUsername)
        tilLastName = findViewById(R.id.tilLastName)
        tilFirstName = findViewById(R.id.tilFirstName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)
    }

    private fun setupFilters() {
        val emojiFilter = android.text.InputFilter { src, _, _, _, _, _ ->
            if (containsEmoji(src.toString())) "" else src
        }
        usernameInput.filters = arrayOf(emojiFilter)
        lastNameInput.filters = arrayOf(emojiFilter)
        firstNameInput.filters = arrayOf(emojiFilter)
    }

    private fun setupObservers() {
        // ✅ Observe loading
        viewModel.isLoading.observe(this) { isLoading ->
            registerButton.isEnabled = !isLoading
            registerButton.text = if (isLoading) "Creating..." else "Register"
        }

        // ✅ Observe register result
        viewModel.registerState.observe(this) { state ->
            if (state.success) {
                val username = usernameInput.text.toString().trim()
                val lastName = lastNameInput.text.toString().trim()
                val firstName = firstNameInput.text.toString().trim()
                val email = emailInput.text.toString().trim()
                val fullName = "$lastName, $firstName"

                if (state.userId > 0) {
                    getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit()
                        .putInt("user_id", state.userId)
                        .putBoolean("is_logged_in", false)
                        .apply()
                }
                getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit()
                    .putString("username", username)
                    .putString("full_name", fullName)
                    .putString("email", email)
                    .apply()

                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, SetupProfileActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupListeners() {
        registerButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val lastName = lastNameInput.text.toString().trim()
            val firstName = firstNameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            clearErrors()

            when {
                username.isEmpty() -> { tilUsername.error = "Username is required"; usernameInput.requestFocus(); return@setOnClickListener }
                containsEmoji(username) -> { tilUsername.error = "No emoji allowed"; usernameInput.requestFocus(); return@setOnClickListener }
                !isValidUsername(username) -> { tilUsername.error = "4–15 chars, letters/numbers/_ only"; usernameInput.requestFocus(); return@setOnClickListener }
                lastName.isEmpty() -> { tilLastName.error = "Last name is required"; lastNameInput.requestFocus(); return@setOnClickListener }
                !isValidName(lastName) -> { tilLastName.error = "Letters, spaces, hyphens and dots only"; lastNameInput.requestFocus(); return@setOnClickListener }
                firstName.isEmpty() -> { tilFirstName.error = "First name is required"; firstNameInput.requestFocus(); return@setOnClickListener }
                !isValidName(firstName) -> { tilFirstName.error = "Letters, spaces, hyphens and dots only"; firstNameInput.requestFocus(); return@setOnClickListener }
                email.isEmpty() -> { tilEmail.error = "Email is required"; emailInput.requestFocus(); return@setOnClickListener }
                !isValidEmail(email) -> { tilEmail.error = "Enter a valid email"; emailInput.requestFocus(); return@setOnClickListener }
                !email.lowercase().endsWith("@gmail.com") -> { tilEmail.error = "Gmail only (example@gmail.com)"; emailInput.requestFocus(); return@setOnClickListener }
                password.isEmpty() -> { tilPassword.error = "Password is required"; passwordInput.requestFocus(); return@setOnClickListener }
                !isStrongPassword(password) -> { tilPassword.error = "Min 8 chars, 1 uppercase, 1 number, 1 special char"; passwordInput.requestFocus(); return@setOnClickListener }
                confirmPassword.isEmpty() -> { tilConfirmPassword.error = "Please confirm your password"; confirmPasswordInput.requestFocus(); return@setOnClickListener }
                password != confirmPassword -> { tilConfirmPassword.error = "Passwords do not match"; confirmPasswordInput.requestFocus(); return@setOnClickListener }
                else -> viewModel.register(username, "$lastName, $firstName", email, password)
            }
        }

        loginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun clearErrors() {
        tilUsername.error = null
        tilLastName.error = null
        tilFirstName.error = null
        tilEmail.error = null
        tilPassword.error = null
        tilConfirmPassword.error = null
    }

    private fun containsEmoji(text: String) = Regex("[\\p{So}\\p{Cn}]").containsMatchIn(text)
    private fun isValidEmail(email: String) = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email)
    private fun isValidUsername(username: String) = Regex("^[a-zA-Z0-9_]{4,15}$").matches(username)
    private fun isValidName(name: String) = Regex("^[a-zA-Z][a-zA-Z .'-]*$").matches(name)
    private fun isStrongPassword(password: String) = Regex("^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$").matches(password)
}