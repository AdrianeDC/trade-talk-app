package com.example.showcaseapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.adapter.BannerAdapter
import com.example.showcaseapp.adapter.SearchProductAdapter
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.repository.AppRepository
import com.example.showcaseapp.viewmodel.HomeViewModel
import com.example.showcaseapp.viewmodel.NotificationViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()
    private val notifViewModel: NotificationViewModel by viewModels()

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var menuIcon: ImageView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var searchSection: LinearLayout
    private lateinit var searchResultsSection: LinearLayout
    private lateinit var mainContent: View
    private lateinit var searchInput: EditText
    private lateinit var closeSearchButton: ImageView
    private lateinit var searchResultsTitle: TextView
    private lateinit var noResultsText: TextView
    private lateinit var recyclerSearchResults: RecyclerView
    private lateinit var recyclerForSale: RecyclerView
    private lateinit var recyclerRecentlyAdded: RecyclerView
    private lateinit var tvNoForSale: TextView
    private lateinit var tvNoRecent: TextView
    private lateinit var tvGreeting: TextView
    private lateinit var drawerProfileImage: ImageView
    private lateinit var drawerFullName: TextView
    private lateinit var drawerUsername: TextView
    private lateinit var bannerViewPager: ViewPager2
    private lateinit var bannerDots: LinearLayout
    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var tvHamburgerBadge: TextView

    private val bannerProducts = mutableListOf<Product>()
    private val bannerHandler = Handler(Looper.getMainLooper())
    private var bannerRunnable: Runnable? = null

    private val searchResults = mutableListOf<Product>()
    private val forSaleProducts = mutableListOf<Product>()
    private val recentProducts = mutableListOf<Product>()

    private lateinit var searchAdapter: SearchProductAdapter
    private lateinit var forSaleAdapter: SearchProductAdapter
    private lateinit var recentAdapter: SearchProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        setupViews()
        setupObservers()
        setupListeners()
        loadDrawerData()
        viewModel.loadProducts()

        if (intent.getBooleanExtra("openSearch", false)) {
            openSearch()
        }
    }

    override fun onPause() {
        super.onPause()
        bannerRunnable?.let { bannerHandler.removeCallbacks(it) }
    }

    override fun onResume() {
        super.onResume()
        loadDrawerData()
        viewModel.loadProducts()
        updateMessageBadge()
        updateNotificationBadge()
        updateTradeBadge()
        updateDrawerBadges()
        if (bannerProducts.isNotEmpty()) {
            bannerRunnable?.let { bannerHandler.postDelayed(it, 3000) }
        }
    }

    private fun setupViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation)
        menuIcon = findViewById(R.id.menuIcon)
        drawerLayout = findViewById(R.id.drawerLayout)
        searchSection = findViewById(R.id.searchSection)
        searchResultsSection = findViewById(R.id.searchResultsSection)
        mainContent = findViewById(R.id.mainContent)
        searchInput = findViewById(R.id.searchInput)
        closeSearchButton = findViewById(R.id.closeSearchButton)
        searchResultsTitle = findViewById(R.id.searchResultsTitle)
        noResultsText = findViewById(R.id.noResultsText)
        recyclerSearchResults = findViewById(R.id.recyclerSearchResults)
        recyclerForSale = findViewById(R.id.recyclerForSale)
        recyclerRecentlyAdded = findViewById(R.id.recyclerRecentlyAdded)
        tvNoForSale = findViewById(R.id.tvNoForSale)
        tvNoRecent = findViewById(R.id.tvNoRecent)
        tvGreeting = findViewById(R.id.tvGreeting)
        drawerProfileImage = findViewById(R.id.drawerProfileImage)
        drawerFullName = findViewById(R.id.drawerFullName)
        drawerUsername = findViewById(R.id.drawerUsername)
        bannerViewPager = findViewById(R.id.bannerViewPager)
        bannerDots = findViewById(R.id.bannerDots)
        tvHamburgerBadge = findViewById(R.id.tvHamburgerBadge)

        bannerAdapter = BannerAdapter(this, bannerProducts) { openProductDetail(it) }
        bannerViewPager.adapter = bannerAdapter

        searchAdapter = SearchProductAdapter(searchResults)
        recyclerSearchResults.layoutManager = GridLayoutManager(this, 2)
        recyclerSearchResults.adapter = searchAdapter

        forSaleAdapter = SearchProductAdapter(forSaleProducts)
        recyclerForSale.layoutManager = GridLayoutManager(this, 2)
        recyclerForSale.adapter = forSaleAdapter
        recyclerForSale.isNestedScrollingEnabled = false

        recentAdapter = SearchProductAdapter(recentProducts)
        recyclerRecentlyAdded.layoutManager = GridLayoutManager(this, 2)
        recyclerRecentlyAdded.adapter = recentAdapter
        recyclerRecentlyAdded.isNestedScrollingEnabled = false

        bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun setupObservers() {
        viewModel.forSaleProducts.observe(this) { products ->
            forSaleProducts.clear()
            forSaleProducts.addAll(products)
            forSaleAdapter.notifyDataSetChanged()

            tvNoForSale.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
            recyclerForSale.visibility = if (products.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.recentProducts.observe(this) { products ->
            recentProducts.clear()
            recentProducts.addAll(products)
            recentAdapter.notifyDataSetChanged()

            tvNoRecent.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
            recyclerRecentlyAdded.visibility = if (products.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.bannerProducts.observe(this) {
            if (it.isNotEmpty()) setupBanner(it)
        }

        viewModel.searchResults.observe(this) { results ->
            searchResults.clear()
            searchResults.addAll(results)
            searchAdapter.notifyDataSetChanged()

            noResultsText.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
            if (results.isEmpty()) {
                noResultsText.text = "No results found for \"${searchInput.text}\""
            }
        }

        viewModel.errorMessage.observe(this) {
            Log.e("MainActivity", it)
        }

        notifViewModel.unreadCount.observe(this) { count ->
            tvHamburgerBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
            if (count > 0) {
                tvHamburgerBadge.text = if (count > 9) "9+" else count.toString()
            }
        }
    }

    private fun loadDrawerData() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val fullName = prefs.getString("full_name", "User") ?: "User"
        val username = prefs.getString("username", "") ?: ""
        val profilePicUrl = prefs.getString("profile_picture_url", "") ?: ""

        tvGreeting.text = "Hello, ${fullName.substringBefore(" ").ifBlank { fullName }}! 👋"
        drawerFullName.text = fullName
        drawerUsername.text = if (username.isNotEmpty()) "@$username" else ""

        if (profilePicUrl.isNotEmpty()) {
            Glide.with(this)
                .load(profilePicUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_placeholder)
                .into(drawerProfileImage)
        } else {
            drawerProfileImage.setImageResource(R.drawable.ic_placeholder)
        }
    }

    private fun updateDrawerBadges() {
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        if (userId == 0) return

        lifecycleScope.launch {
            try {
                val resp = AppRepository().getOrders(userId, "selling", "active")
                val count = resp.body()?.orders?.count { it.status == "placed" } ?: 0
            } catch (_: Exception) {
            }

            try {
                val resp = AppRepository().getOrders(userId, "buying", "active")
                val count = resp.body()?.orders?.count { it.status == "shipped" } ?: 0
            } catch (_: Exception) {
            }
        }
    }

    private fun updateTradeBadge() {
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        if (userId == 0) return

        lifecycleScope.launch {
            try {
                val response = AppRepository().getRequests(userId, "received")
                val count = response.body()?.requests
                    ?.count { it.status == "pending" && it.request_type == "trade" } ?: 0

                val badge = bottomNavigation.getOrCreateBadge(R.id.nav_trade)
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    bottomNavigation.removeBadge(R.id.nav_trade)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun updateMessageBadge() {
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        if (userId == 0) return

        lifecycleScope.launch {
            try {
                val response = AppRepository().getConversations(userId)
                val count = response.body()?.conversations?.sumOf { it.unread_count } ?: 0

                val badge = bottomNavigation.getOrCreateBadge(R.id.nav_messages)
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    bottomNavigation.removeBadge(R.id.nav_messages)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun updateNotificationBadge() {
        val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
        if (userId == 0) return

        notifViewModel.loadNotifications(userId)
    }

    private fun setupBanner(products: List<Product>) {
        bannerRunnable?.let { bannerHandler.removeCallbacks(it) }

        bannerProducts.clear()
        bannerProducts.addAll(products.take(5))
        bannerAdapter.notifyDataSetChanged()

        bannerDots.removeAllViews()

        bannerProducts.forEachIndexed { index, _ ->
            bannerDots.addView(ImageView(this).apply {
                setImageResource(if (index == 0) R.drawable.dot_active else R.drawable.dot_inactive)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(6, 0, 6, 0)
                }
            })
        }

        bannerViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                bannerProducts.forEachIndexed { i, _ ->
                    (bannerDots.getChildAt(i) as? ImageView)?.setImageResource(
                        if (i == position) R.drawable.dot_active else R.drawable.dot_inactive
                    )
                }
            }
        })

        bannerRunnable = object : Runnable {
            override fun run() {
                if (bannerProducts.isEmpty()) return
                bannerViewPager.setCurrentItem(
                    (bannerViewPager.currentItem + 1) % bannerProducts.size,
                    true
                )
                bannerHandler.postDelayed(this, 3000)
            }
        }

        bannerHandler.postDelayed(bannerRunnable!!, 3000)
    }

    private fun openProductDetail(product: Product) {
        startActivity(Intent(this, ProductDetailActivity::class.java).apply {
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.listing_id)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_TITLE, product.title)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_DESC, product.description ?: "")
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_PRICE, product.price)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_CATEGORY, product.category_name ?: "")
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_IMAGE, product.image_url ?: "")
            putExtra(
                ProductDetailActivity.EXTRA_PRODUCT_SELLER,
                product.full_name ?: product.username ?: "Unknown"
            )
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_FOR_SALE, product.isForSale())
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_SELLER_ID, product.user_id)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_PURPOSE, product.purpose)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_AVAILABILITY, product.availability)
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_LOCATION, product.location_name ?: "")
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_STOCK, product.stock ?: 0)
        })
    }

    private fun setupListeners() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_discover -> {
                    startActivity(Intent(this, DiscoverActivity::class.java))
                    true
                }
                R.id.nav_trade -> {
                    startActivity(Intent(this, TradeInboxActivity::class.java))
                    true
                }
                R.id.nav_messages -> {
                    startActivity(Intent(this, MessagesActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        menuIcon.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        drawerLayout.addDrawerListener(object : DrawerLayout.DrawerListener {
            override fun onDrawerOpened(drawerView: View) {
                val userId = getSharedPreferences("app_prefs", MODE_PRIVATE).getInt("user_id", 0)
                if (userId > 0) {
                    lifecycleScope.launch {
                        try {
                            AppRepository().markNotificationsRead(userId)
                            notifViewModel.loadNotifications(userId)
                        } catch (_: Exception) {
                        }
                    }
                }
            }

            override fun onDrawerClosed(drawerView: View) {}
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {}
            override fun onDrawerStateChanged(newState: Int) {}
        })

        findViewById<ImageView>(R.id.searchIcon).setOnClickListener { openSearch() }
        findViewById<TextView>(R.id.searchText).setOnClickListener { openSearch() }
        closeSearchButton.setOnClickListener { closeSearch() }

        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        findViewById<Chip>(R.id.chipAnimeSearch).setOnClickListener {
            searchInput.setText("Action Figures")
            performSearch()
        }

        findViewById<Chip>(R.id.chipCardsSearch).setOnClickListener {
            searchInput.setText("Trading Cards")
            performSearch()
        }

        findViewById<Chip>(R.id.chipVintageSearch).setOnClickListener {
            searchInput.setText("Comic Books")
            performSearch()
        }

        findViewById<Chip>(R.id.chipAnime).setOnClickListener {
            openDiscoverWithCategory("Action Figures")
        }

        findViewById<Chip>(R.id.chipGoods).setOnClickListener {
            openDiscoverWithCategory("Trading Cards")
        }

        findViewById<Chip>(R.id.chipLabuto).setOnClickListener {
            openDiscoverWithCategory("Comic Books")
        }

        findViewById<Chip>(R.id.chipToys).setOnClickListener {
            openDiscoverWithCategory("Video Games")
        }

        findViewById<TextView>(R.id.tvSeeAllCategories).setOnClickListener {
            startActivity(Intent(this, DiscoverActivity::class.java))
        }

        findViewById<TextView>(R.id.tvSeeAllForSale).setOnClickListener {
            startActivity(Intent(this, DiscoverActivity::class.java).apply {
                putExtra("open_section", "for_sale")
            })
        }

        findViewById<TextView>(R.id.tvSeeAllRecent).setOnClickListener {
            startActivity(Intent(this, DiscoverActivity::class.java).apply {
                putExtra("open_section", "recent")
            })
        }

        setupMenuItems()
    }

    private fun openDiscoverWithCategory(category: String) {
        startActivity(Intent(this, DiscoverActivity::class.java).apply {
            putExtra("selected_category", category)
        })
    }

    private fun openSearch() {
        searchSection.visibility = View.VISIBLE
        mainContent.visibility = View.GONE
        searchInput.requestFocus()

        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun closeSearch() {
        searchSection.visibility = View.GONE
        searchResultsSection.visibility = View.GONE
        mainContent.visibility = View.VISIBLE
        searchInput.text.clear()
        searchResults.clear()
        searchAdapter.notifyDataSetChanged()

        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(searchInput.windowToken, 0)
    }

    private fun performSearch() {
        val query = searchInput.text.toString().trim()
        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            return
        }

        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(searchInput.windowToken, 0)

        searchResultsSection.visibility = View.VISIBLE
        searchResultsTitle.text = "Results for \"$query\""
        noResultsText.visibility = View.GONE
        viewModel.searchProducts(query)
    }

    private fun setupMenuItems() {
        findViewById<TextView>(R.id.menuUserProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuMessages).setOnClickListener {
            startActivity(Intent(this, MessagesActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuCollectibles).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuListing).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuOrderHistory).setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuContactUs).setOnClickListener {
            startActivity(Intent(this, ContactActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuAboutUs).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
            drawerLayout.closeDrawers()
        }

        findViewById<TextView>(R.id.menuLogout).setOnClickListener {
            drawerLayout.closeDrawers()
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out") { _, _ ->
                    getSharedPreferences("app_prefs", MODE_PRIVATE).edit().clear().apply()
                    startActivity(Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onBackPressed() {
        when {
            drawerLayout.isDrawerOpen(GravityCompat.START) -> {
                drawerLayout.closeDrawer(GravityCompat.START)
            }
            searchSection.visibility == View.VISIBLE -> {
                closeSearch()
            }
            else -> super.onBackPressed()
        }
    }
}