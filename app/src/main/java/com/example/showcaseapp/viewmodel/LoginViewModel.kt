package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.LoginRequest
import com.example.showcaseapp.data.ResetPasswordRequest
import com.example.showcaseapp.data.User
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

data class LoginState(
    val success: Boolean = false,
    val message: String = "",
    val user: User? = null
)

data class ResetPasswordState(
    val success: Boolean = false,
    val message: String = ""
)

class LoginViewModel : ViewModel() {

    private val repository = AppRepository()

    val loginState = MutableLiveData<LoginState>()
    val resetState = MutableLiveData<ResetPasswordState>()
    val isLoading = MutableLiveData<Boolean>()
    val isResetting = MutableLiveData<Boolean>()

    fun login(email: String, password: String) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body()?.success == true) {
                    val user = response.body()?.user ?: response.body()?.data
                    loginState.value = LoginState(success = true, user = user)
                } else {
                    loginState.value = LoginState(
                        success = false,
                        message = response.body()?.message ?: "Login failed"
                    )
                }
            } catch (e: Exception) {
                loginState.value = LoginState(success = false, message = "Error: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    fun resetPassword(email: String, newPassword: String) {
        isResetting.value = true
        viewModelScope.launch {
            try {
                val response = repository.resetPassword(ResetPasswordRequest(email, newPassword))
                if (response.isSuccessful && response.body()?.success == true) {
                    resetState.value = ResetPasswordState(success = true)
                } else {
                    resetState.value = ResetPasswordState(
                        success = false,
                        message = response.body()?.message ?: "Reset failed"
                    )
                }
            } catch (e: Exception) {
                resetState.value = ResetPasswordState(success = false, message = "Error: ${e.message}")
            } finally {
                isResetting.value = false
            }
        }
    }
}