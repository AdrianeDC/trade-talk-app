package com.example.showcaseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Order
import com.example.showcaseapp.data.PlaceOrderRequest
import com.example.showcaseapp.data.ShipOrderRequest
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository()

    val orders           = MutableLiveData<List<Order>>()
    val shipResult       = MutableLiveData<Pair<Boolean, String>>()
    val confirmResult    = MutableLiveData<Triple<Boolean, String, Int>>()
    val acceptResult     = MutableLiveData<Pair<Boolean, String>>()
    val declineResult    = MutableLiveData<Pair<Boolean, String>>()
    val errorMessage     = MutableLiveData<String?>()
    val isLoading        = MutableLiveData<Boolean>()
    val placeOrderResult = MutableLiveData<Pair<Boolean, String>>()

    fun placeOrder(userId: Int, requestId: Int, address: String, phone: String, quantity: Int = 1) {
        isLoading.postValue(true)
        viewModelScope.launch {
            try {
                val request = PlaceOrderRequest(
                    buyer_id   = userId,
                    request_id = requestId,
                    address    = address,
                    phone      = phone,
                    quantity   = quantity
                )
                val response = repository.placeOrder(request)
                val body = response.body()
                placeOrderResult.postValue(
                    Pair(body?.success == true, body?.message ?: "Failed to place order")
                )
            } catch (e: Exception) {
                placeOrderResult.postValue(Pair(false, e.message ?: "Error"))
            } finally {
                isLoading.postValue(false)
            }
        }
    }

    fun loadOrders(userId: Int, type: String, status: String) {
        viewModelScope.launch {
            try {
                val response = repository.getOrders(userId, type, status)
                if (response.isSuccessful) {
                    val body = response.body()
                    orders.postValue(if (body?.success == true) body.orders else emptyList())
                } else {
                    orders.postValue(emptyList())
                }
            } catch (e: Exception) {
                orders.postValue(emptyList())
            }
        }
    }

    fun shipOrder(userId: Int, requestId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.shipOrder(ShipOrderRequest(userId, requestId))
                val body = response.body()
                shipResult.postValue(Pair(body?.success == true, body?.message ?: ""))
            } catch (e: Exception) {
                shipResult.postValue(Pair(false, e.message ?: "Error"))
            }
        }
    }

    fun confirmReceived(userId: Int, requestId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.confirmReceived(userId, requestId)
                if (response.isSuccessful) {
                    val body          = response.body()
                    val success       = body?.success == true
                    val message       = body?.message ?: if (success) "Done!" else "Server error"
                    val transactionId = body?.transaction_id ?: 0
                    confirmResult.postValue(Triple(success, message, transactionId))
                    if (!success) errorMessage.postValue(message)
                } else {
                    confirmResult.postValue(Triple(false, "Request failed", 0))
                    errorMessage.postValue("HTTP ${response.code()}")
                }
            } catch (e: Exception) {
                confirmResult.postValue(Triple(false, e.message ?: "Network error", 0))
                errorMessage.postValue(e.message ?: "Network error")
            }
        }
    }

    fun acceptOrder(userId: Int, requestId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.acceptOrder(userId, requestId, "accept")
                val body = response.body()
                acceptResult.postValue(Pair(body?.success == true, body?.message ?: ""))
            } catch (e: Exception) {
                acceptResult.postValue(Pair(false, e.message ?: "Error"))
            }
        }
    }

    fun declineOrder(userId: Int, requestId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.acceptOrder(userId, requestId, "decline")
                val body = response.body()
                declineResult.postValue(Pair(body?.success == true, body?.message ?: ""))
            } catch (e: Exception) {
                declineResult.postValue(Pair(false, e.message ?: "Error"))
            }
        }
    }
}