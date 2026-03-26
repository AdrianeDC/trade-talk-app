package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class AddProductState(
    val success: Boolean = false,
    val message: String = ""
)

data class UpdateProductState(
    val success: Boolean = false,
    val message: String = ""
)

class AddProductViewModel : ViewModel() {

    private val repository = AppRepository()

    val addProductState    = MutableLiveData<AddProductState>()
    val updateProductState = MutableLiveData<UpdateProductState>()
    val isLoading          = MutableLiveData<Boolean>()

    fun createProduct(body: MultipartBody) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.createListing(body)  // ✅ was createProduct
                if (response.isSuccessful && response.body()?.success == true) {
                    addProductState.value = AddProductState(success = true)
                } else {
                    addProductState.value = AddProductState(
                        success = false,
                        message = response.body()?.message ?: "Failed to create listing"
                    )
                }
            } catch (e: Exception) {
                addProductState.value = AddProductState(
                    success = false,
                    message = "Error: ${e.message}"
                )
            } finally {
                isLoading.value = false
            }
        }
    }

    fun updateProduct(body: MultipartBody) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.updateListing(body)  // ✅ was updateProduct
                if (response.isSuccessful && response.body()?.success == true) {
                    updateProductState.value = UpdateProductState(success = true)
                } else {
                    updateProductState.value = UpdateProductState(
                        success = false,
                        message = response.body()?.message ?: "Update failed"
                    )
                }
            } catch (e: Exception) {
                updateProductState.value = UpdateProductState(
                    success = false,
                    message = "Error: ${e.message}"
                )
            } finally {
                isLoading.value = false
            }
        }
    }
}