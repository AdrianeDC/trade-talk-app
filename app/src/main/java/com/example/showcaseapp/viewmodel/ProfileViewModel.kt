package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ProfileUpdateState(
    val success: Boolean = false,
    val message: String = "",
    val profilePicUrl: String = ""
)

class ProfileViewModel : ViewModel() {

    private val repository = AppRepository()

    val userProducts        = MutableLiveData<List<Product>>()
    val profileUpdateState  = MutableLiveData<ProfileUpdateState>()
    val isLoading           = MutableLiveData<Boolean>()

    fun loadUserProducts(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getUserListings(userId) // ✅ was getUserProducts
                if (response.isSuccessful && response.body()?.success == true) {
                    // ✅ was .products — now .listings
                    userProducts.value = response.body()?.listings ?: emptyList()
                }
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    // ✅ Load only sell listings for trade item picker
    fun loadUserSellListings(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getUserListings(userId, purpose = "sell")
                if (response.isSuccessful && response.body()?.success == true) {
                    userProducts.value = (response.body()?.listings ?: emptyList())
                        .filter { it.isForSale() } // available sell items only
                }
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    fun updateProfile(body: MultipartBody) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.updateProfile(body)
                if (response.isSuccessful && response.body()?.success == true) {
                    profileUpdateState.value = ProfileUpdateState(
                        success      = true,
                        profilePicUrl = response.body()?.profile_picture_url ?: ""
                    )
                } else {
                    profileUpdateState.value = ProfileUpdateState(
                        success = false,
                        message = response.body()?.message ?: "Update failed"
                    )
                }
            } catch (e: Exception) {
                profileUpdateState.value = ProfileUpdateState(
                    success = false,
                    message = "Error: ${e.message}"
                )
            } finally {
                isLoading.value = false
            }
        }
    }
}