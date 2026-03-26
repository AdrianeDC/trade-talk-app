package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.RegisterRequest
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

data class RegisterState(
    val success: Boolean = false,
    val message: String = "",
    val userId: Int = 0
)

class RegisterViewModel : ViewModel() {

    private val repository = AppRepository()

    val registerState = MutableLiveData<RegisterState>()
    val isLoading = MutableLiveData<Boolean>()

    fun register(username: String, fullName: String, email: String, password: String) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val parts = fullName.trim().split("\\s+".toRegex(), limit = 2)
                val firstName = parts.getOrElse(0) { "" }
                val lastName = parts.getOrElse(1) { "" }

                val response = repository.register(
                    RegisterRequest(
                        username = username,
                        email = email,
                        password = password,
                        first_name = firstName,
                        last_name = lastName
                    )
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val userId = response.body()?.user_id
                        ?: response.body()?.user?.user_id
                        ?: 0
                    registerState.value = RegisterState(success = true, userId = userId)
                } else {
                    registerState.value = RegisterState(
                        success = false,
                        message = response.body()?.message ?: "Registration failed"
                    )
                }
            } catch (e: Exception) {
                registerState.value = RegisterState(
                    success = false,
                    message = "Error: ${e.message}"
                )
            } finally {
                isLoading.value = false
            }
        }
    }
}