package com.example.showcaseapp.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.showcaseapp.R
import com.example.showcaseapp.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("is_logged_in", false)) {
            if (prefs.getBoolean("profile_completed", false)) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, SetupProfileActivity::class.java))
            }
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerLink = findViewById<TextView>(R.id.registerLink)
        val forgotPasswordLink = findViewById<TextView>(R.id.forgotPasswordLink)

        // ✅ Observe loading
        viewModel.isLoading.observe(this) { isLoading ->
            loginButton.isEnabled = !isLoading
            loginButton.text = if (isLoading) "Logging in..." else "Login"
        }

        // ✅ Observe login result
        viewModel.loginState.observe(this) { state ->
            if (state.success) {
                val user = state.user ?: return@observe
                val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                val existingPicUrl = prefs.getString("profile_picture_url", "") ?: ""
                val newPicUrl = user.profile_picture_url ?: ""
                val finalPicUrl = if (newPicUrl.isNotEmpty()) newPicUrl else existingPicUrl

                prefs.edit()
                    .putInt("user_id", user.user_id)
                    .putString("username", user.username)
                    .putString("full_name", user.full_name)
                    .putString("email", user.email)
                    .putString("location", user.location)
                    .putString("address", user.address)
                    .putString("profile_picture_url", finalPicUrl)
                    .putBoolean("is_logged_in", true)
                    .putBoolean("profile_completed", true)
                    .apply()

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        // ✅ Observe reset password result
        viewModel.resetState.observe(this) { state ->
            if (state.success) {
                Toast.makeText(this, "✅ Password updated! Please log in again.", Toast.LENGTH_LONG).show()
            } else {
                if (state.message.isNotEmpty()) {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            when {
                email.isEmpty() -> Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
                password.isEmpty() -> Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
                else -> viewModel.login(email, password)
            }
        }

        registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        forgotPasswordLink.setOnClickListener {
            showForgotPasswordDialog(emailInput.text.toString().trim())
        }
    }

    private fun showForgotPasswordDialog(prefilledEmail: String) {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_forgot_password, null)

        val etEmail = v.findViewById<EditText>(R.id.etForgotEmail)
        val etNewPass = v.findViewById<EditText>(R.id.etForgotNewPassword)
        val etConfirm = v.findViewById<EditText>(R.id.etForgotConfirmPassword)
        val btnCancel = v.findViewById<Button>(R.id.btnCancelReset)
        val btnConfirm = v.findViewById<Button>(R.id.btnConfirmReset)

        etEmail.setText(prefilledEmail)

        val dialog = AlertDialog.Builder(this)
            .setView(v)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        btnCancel.setOnClickListener { dialog.dismiss() }

        // ✅ Observe resetting state to update button
        viewModel.isResetting.observe(this) { isResetting ->
            btnConfirm.isEnabled = !isResetting
            btnConfirm.text = if (isResetting) "Updating..." else "Update"
        }

        btnConfirm.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val newPass = etNewPass.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()

            when {
                email.isEmpty() -> Toast.makeText(this, "Enter your email", Toast.LENGTH_SHORT).show()
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                newPass.isEmpty() -> Toast.makeText(this, "Enter a new password", Toast.LENGTH_SHORT).show()
                confirm.isEmpty() -> Toast.makeText(this, "Confirm your password", Toast.LENGTH_SHORT).show()
                newPass.length < 8 -> Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                !newPass.any { it.isUpperCase() } -> Toast.makeText(this, "Password must have at least 1 uppercase letter", Toast.LENGTH_SHORT).show()
                !newPass.any { it.isDigit() } -> Toast.makeText(this, "Password must have at least 1 number", Toast.LENGTH_SHORT).show()
                !newPass.any { "!@#\$%^&*()_+-=[]{}|;':\",./<>?".contains(it) } -> Toast.makeText(this, "Password must have at least 1 special character", Toast.LENGTH_SHORT).show()
                newPass != confirm -> Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                else -> {
                    viewModel.resetPassword(email, newPass)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}