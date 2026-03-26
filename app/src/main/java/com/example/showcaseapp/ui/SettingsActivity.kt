package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.showcaseapp.R

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Change Password
        findViewById<LinearLayout>(R.id.settingChangePassword).setOnClickListener {
            Toast.makeText(this, "Change password coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Edit Profile
        findViewById<LinearLayout>(R.id.settingEditProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // About Us
        findViewById<LinearLayout>(R.id.settingAboutUs).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        // Contact Us
        findViewById<LinearLayout>(R.id.settingContactUs).setOnClickListener {
            startActivity(Intent(this, ContactActivity::class.java))
        }

        // Logout
        findViewById<LinearLayout>(R.id.settingLogout).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out") { _, _ ->
                    getSharedPreferences("app_prefs", MODE_PRIVATE).edit().clear().apply()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}