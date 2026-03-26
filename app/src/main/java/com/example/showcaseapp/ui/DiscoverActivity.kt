package com.example.showcaseapp.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.SearchProductAdapter
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.viewmodel.HomeViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class DiscoverActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var scrollContent: View
    private lateinit var searchResultsContainer: LinearLayout
    private lateinit var recyclerDiscover: RecyclerView
    private lateinit var tvNoResults: TextView
    private lateinit var tvTopBarSubtitle: TextView
    private lateinit var purposeChipGroup: LinearLayout

    private val productList = mutableListOf<Product>()
    private lateinit var discoverAdapter: SearchProductAdapter

    private var currentCategory = ""
    private var currentPurpose = "all"

    private val purposeOptions = listOf("all", "sell", "showcase")
    private val purposeChips = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_discover)

        setupViews()
        setupObservers()
        setupListeners()
        handleIntentExtras()
    }

    private fun setupViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation)
        scrollContent = findViewById(R.id.scrollContent)
        searchResultsContainer = findViewById(R.id.searchResultsContainer)
        recyclerDiscover = findViewById(R.id.recyclerDiscover)
        tvNoResults = findViewById(R.id.tvNoResults)
        tvTopBarSubtitle = findViewById(R.id.tvTopBarSubtitle)
        purposeChipGroup = findViewById(R.id.purposeChipGroup)

        bottomNavigation.selectedItemId = R.id.nav_discover

        discoverAdapter = SearchProductAdapter(productList)
        recyclerDiscover.layoutManager = GridLayoutManager(this, 2)
        recyclerDiscover.adapter = discoverAdapter

        buildPurposeChips()
    }

    private fun buildPurposeChips() {
        purposeChipGroup.removeAllViews()
        purposeChips.clear()

        purposeOptions.forEach { purpose ->
            val label = when (purpose) {
                "all" -> "All"
                "sell" -> "For Sale"
                "showcase" -> "Showcase"
                else -> purpose
            }

            val chip = TextView(this).apply {
                text = label
                textSize = 12f
                setPadding(28, 14, 28, 14)
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 8, 0)
                }

                setOnClickListener {
                    currentPurpose = purpose
                    updatePurposeChips()
                    loadCategoryResults()
                }
            }

            purposeChips.add(chip)
            purposeChipGroup.addView(chip)
        }

        updatePurposeChips()
    }

    private fun updatePurposeChips() {
        purposeChips.forEachIndexed { i, chip ->
            if (purposeOptions[i] == currentPurpose) {
                chip.setBackgroundResource(R.drawable.badge_for_sale)
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setBackgroundResource(R.drawable.chip_background)
                chip.setTextColor(ContextCompat.getColor(this, R.color.black))
            }
        }
    }

    private fun setupObservers() {
        viewModel.searchResults.observe(this) { results ->
            val filtered = when (currentPurpose) {
                "sell" -> results.filter { it.purpose == "sell" }
                "showcase" -> results.filter { it.purpose == "showcase" }
                else -> results
            }

            productList.clear()
            productList.addAll(filtered)
            discoverAdapter.notifyDataSetChanged()
            tvNoResults.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotBlank()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            if (searchResultsContainer.visibility == View.VISIBLE) {
                showBrowseContent()
            } else {
                finish()
            }
        }

        findViewById<View>(R.id.categoryAnime).setOnClickListener { openCategory("Action Figures") }
        findViewById<View>(R.id.categoryCards).setOnClickListener { openCategory("Trading Cards") }
        findViewById<View>(R.id.categoryFigures).setOnClickListener { openCategory("Comic Books") }
        findViewById<View>(R.id.categoryToys).setOnClickListener { openCategory("Video Games") }
        findViewById<View>(R.id.categoryMemorabilia).setOnClickListener { openCategory("Memorabilia") }
        findViewById<View>(R.id.categoryPlushies).setOnClickListener { openCategory("Plushies") }
        findViewById<View>(R.id.categoryModelKits).setOnClickListener { openCategory("Model Kits") }
        findViewById<View>(R.id.categoryCardsNew).setOnClickListener { openCategory("Cards") }
        findViewById<View>(R.id.categoryCosplay).setOnClickListener { openCategory("Cosplay Items") }
        findViewById<View>(R.id.categoryDesignerToys).setOnClickListener { openCategory("Designer Toys") }
        findViewById<View>(R.id.categoryHotWheels).setOnClickListener { openCategory("Hot Wheels") }
        findViewById<View>(R.id.categoryMysteryBoxes).setOnClickListener { openCategory("Mystery/Blind Boxes") }
        findViewById<View>(R.id.categoryCoins).setOnClickListener { openCategory("Coins") }

        findViewById<TextView>(R.id.btnBackToCategories).setOnClickListener {
            showBrowseContent()
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_discover -> true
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
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun handleIntentExtras() {
        val selectedCategory = intent.getStringExtra("selected_category")
        val openSection = intent.getStringExtra("open_section")

        when {
            !selectedCategory.isNullOrBlank() -> {
                openCategory(selectedCategory)
            }
            openSection == "for_sale" -> {
                currentCategory = ""
                currentPurpose = "sell"
                tvTopBarSubtitle.text = "FOR SALE"
                scrollContent.visibility = View.GONE
                searchResultsContainer.visibility = View.VISIBLE
                updatePurposeChips()
                viewModel.loadProducts()
            }
            openSection == "recent" -> {
                currentCategory = ""
                currentPurpose = "all"
                tvTopBarSubtitle.text = "RECENTLY ADDED"
                scrollContent.visibility = View.GONE
                searchResultsContainer.visibility = View.VISIBLE
                updatePurposeChips()
                viewModel.loadProducts()
            }
            else -> {
                showBrowseContent()
            }
        }
    }

    private fun openCategory(category: String) {
        currentCategory = category
        currentPurpose = "all"
        updatePurposeChips()
        tvTopBarSubtitle.text = category.uppercase()
        scrollContent.visibility = View.GONE
        searchResultsContainer.visibility = View.VISIBLE
        tvNoResults.visibility = View.GONE
        loadCategoryResults()
    }

    private fun loadCategoryResults() {
        if (currentCategory.isNotBlank()) {
            viewModel.searchProducts(currentCategory)
        } else {
            viewModel.loadProducts()
        }
    }

    private fun showBrowseContent() {
        currentCategory = ""
        currentPurpose = "all"
        updatePurposeChips()
        tvTopBarSubtitle.text = "BROWSE CATEGORIES"
        scrollContent.visibility = View.VISIBLE
        searchResultsContainer.visibility = View.GONE
        productList.clear()
        discoverAdapter.notifyDataSetChanged()
    }

    override fun onBackPressed() {
        if (searchResultsContainer.visibility == View.VISIBLE) {
            showBrowseContent()
        } else {
            super.onBackPressed()
        }
    }
}