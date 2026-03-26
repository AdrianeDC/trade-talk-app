package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Category
import com.example.showcaseapp.data.Location
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository = AppRepository()

    val forSaleProducts = MutableLiveData<List<Product>>()
    val recentProducts = MutableLiveData<List<Product>>()
    val bannerProducts = MutableLiveData<List<Product>>()
    val searchResults = MutableLiveData<List<Product>>()
    val categories = MutableLiveData<List<Category>>()
    val locations = MutableLiveData<List<Location>>()
    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()

    var currentCategory: String? = null

    fun loadProducts() {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getListings(limit = 20)
                if (response.isSuccessful && response.body()?.success == true) {
                    val listings = response.body()?.listings ?: emptyList()
                    forSaleProducts.value = listings.filter { it.isForSale() }
                    recentProducts.value = listings.take(6)
                    bannerProducts.value = listings.filter { it.isForSale() }.take(5)
                } else {
                    errorMessage.value = "Failed to load listings"
                    forSaleProducts.value = emptyList()
                    recentProducts.value = emptyList()
                    bannerProducts.value = emptyList()
                }
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
                forSaleProducts.value = emptyList()
                recentProducts.value = emptyList()
                bannerProducts.value = emptyList()
            } finally {
                isLoading.value = false
            }
        }
    }

    fun searchProducts(query: String) {
        viewModelScope.launch {
            try {
                val response = repository.searchListings(query)
                if (response.isSuccessful && response.body()?.success == true) {
                    searchResults.value = response.body()?.results ?: emptyList()
                } else {
                    searchResults.value = emptyList()
                    errorMessage.value = "Search failed"
                }
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
                searchResults.value = emptyList()
            }
        }
    }

    fun loadProductsByCategory(category: String) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getListings(category = category, limit = 50)
                if (response.isSuccessful && response.body()?.success == true) {
                    val listings = response.body()?.listings ?: emptyList()
                    forSaleProducts.value = listings.filter { it.isForSale() }
                    recentProducts.value = listings.take(6)
                } else {
                    errorMessage.value = "Failed to load category"
                    forSaleProducts.value = emptyList()
                    recentProducts.value = emptyList()
                }
            } catch (e: Exception) {
                errorMessage.value = "Failed to load category: ${e.message}"
                forSaleProducts.value = emptyList()
                recentProducts.value = emptyList()
            } finally {
                isLoading.value = false
            }
        }
    }

    fun loadUserListings(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getUserListings(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    recentProducts.value = response.body()?.listings ?: emptyList()
                } else {
                    errorMessage.value = "Failed to load user listings"
                }
            } catch (e: Exception) {
                errorMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            try {
                val response = repository.getCategories()
                if (response.isSuccessful && response.body()?.success == true) {
                    categories.value = response.body()?.categories ?: emptyList()
                }
            } catch (e: Exception) {
                errorMessage.value = "Failed to load categories: ${e.message}"
            }
        }
    }

    fun loadLocations() {
        viewModelScope.launch {
            try {
                val response = repository.getLocations()
                if (response.isSuccessful && response.body()?.success == true) {
                    locations.value = response.body()?.locations ?: emptyList()
                }
            } catch (e: Exception) {
                errorMessage.value = "Failed to load locations: ${e.message}"
            }
        }
    }
}