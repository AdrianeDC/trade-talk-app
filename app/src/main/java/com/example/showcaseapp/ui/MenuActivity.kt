package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.showcaseapp.ui.ProfileActivity
import com.example.showcaseapp.R

class MenuActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        drawerLayout = findViewById(R.id.drawerLayout)

        // Open drawer by default
        drawerLayout.openDrawer(GravityCompat.START)

        setupMenuListeners()
    }

    private fun setupMenuListeners() {
        findViewById<TextView>(R.id.menuUserProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuMessages).setOnClickListener {
            // Navigate to messages
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuCollectibles).setOnClickListener {
            // Navigate to collectibles
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuListing).setOnClickListener {
            // Navigate to listing
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuFavorite).setOnClickListener {
            // Navigate to favorites
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuOrderHistory).setOnClickListener {
            // Navigate to order history
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuArchive).setOnClickListener {
            // Navigate to archive
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuSettings).setOnClickListener {
            // Navigate to settings
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuContactUs).setOnClickListener {
            // Navigate to contact
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuAboutUs).setOnClickListener {
            // Navigate to about
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuLogout).setOnClickListener {
            // Handle logout
            drawerLayout.closeDrawers()
        }
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}