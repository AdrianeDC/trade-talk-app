package com.example.showcaseapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.RespondRequestBody
import com.example.showcaseapp.data.SendRequestBody
import com.example.showcaseapp.data.TradeRequest
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.launch

data class TradeRequestState(
    val success: Boolean = false,
    val message: String = "",
    val status: String? = null,
    val requestId: Int? = null,
    val otherUserId: Int? = null,
    val otherUserName: String? = null
)

class TradeViewModel : ViewModel() {

    private val repository = AppRepository()

    val sendState        = MutableLiveData<TradeRequestState>()
    val respondState     = MutableLiveData<TradeRequestState>()
    val markSentState    = MutableLiveData<TradeRequestState>()
    val receivedRequests = MutableLiveData<List<TradeRequest>>()
    val sentRequests     = MutableLiveData<List<TradeRequest>>()
    val isLoading        = MutableLiveData<Boolean>()

    fun sendTradeRequest(
        buyerId: Int,
        listingId: Int,
        offeredListingId: Int,
        message: String
    ) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.sendRequest(
                    SendRequestBody(
                        buyer_id           = buyerId,
                        listing_id         = listingId,
                        request_type       = "trade",
                        offered_listing_id = offeredListingId,
                        message            = message.ifEmpty { null }
                    )
                )
                sendState.value = if (response.isSuccessful && response.body()?.success == true) {
                    TradeRequestState(success = true, message = "Trade request sent!")
                } else {
                    TradeRequestState(success = false, message = response.body()?.message ?: "Failed to send request")
                }
            } catch (e: Exception) {
                sendState.value = TradeRequestState(success = false, message = "Error: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    fun sendBuyRequest(
        buyerId: Int,
        listingId: Int,
        message: String? = null
    ) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = repository.sendRequest(
                    SendRequestBody(
                        buyer_id           = buyerId,
                        listing_id         = listingId,
                        request_type       = "buy",
                        offered_listing_id = null,
                        message            = message
                    )
                )
                sendState.value = if (response.isSuccessful && response.body()?.success == true) {
                    TradeRequestState(success = true, message = "Buy request sent!")
                } else {
                    TradeRequestState(success = false, message = response.body()?.message ?: "Failed to send request")
                }
            } catch (e: Exception) {
                sendState.value = TradeRequestState(success = false, message = "Error: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    fun loadReceivedRequests(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getRequests(userId, "received")
                receivedRequests.postValue(
                    if (response.isSuccessful && response.body()?.success == true)
                        response.body()?.requests ?: emptyList()
                    else emptyList()
                )
            } catch (_: Exception) {
                receivedRequests.postValue(emptyList())
            }
        }
    }

    fun loadSentRequests(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getRequests(userId, "sent")
                sentRequests.postValue(
                    if (response.isSuccessful && response.body()?.success == true)
                        response.body()?.requests ?: emptyList()
                    else emptyList()
                )
            } catch (_: Exception) {
                sentRequests.postValue(emptyList())
            }
        }
    }

    fun respondToRequest(request: TradeRequest, status: String, userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.respondRequest(RespondRequestBody(request.request_id, status, userId))
                if (response.isSuccessful && response.body()?.success == true) {
                    respondState.postValue(TradeRequestState(
                        success       = true,
                        message       = "Request $status!",
                        status        = status,
                        requestId     = request.request_id,
                        otherUserId   = request.buyer_id,
                        otherUserName = request.requester_name ?: request.requester_username ?: "Trader"
                    ))
                    loadReceivedRequests(userId)
                } else {
                    respondState.postValue(TradeRequestState(
                        success   = false,
                        message   = response.body()?.message ?: "Failed",
                        status    = status,
                        requestId = request.request_id
                    ))
                }
            } catch (e: Exception) {
                respondState.postValue(TradeRequestState(
                    success   = false,
                    message   = "Error: ${e.message}",
                    status    = status,
                    requestId = request.request_id
                ))
            }
        }
    }

    // Backward-compatible overload
    fun respondToRequest(requestId: Int, status: String, userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.respondRequest(RespondRequestBody(requestId, status, userId))
                respondState.postValue(
                    if (response.isSuccessful && response.body()?.success == true)
                        TradeRequestState(success = true, message = "Request $status!", status = status, requestId = requestId)
                    else
                        TradeRequestState(success = false, message = response.body()?.message ?: "Failed", status = status, requestId = requestId)
                )
                loadReceivedRequests(userId)
            } catch (e: Exception) {
                respondState.postValue(TradeRequestState(success = false, message = "Error: ${e.message}", status = status, requestId = requestId))
            }
        }
    }

    // isBuyer = true when called from Sent tab, false when called from Received tab
    fun markTradeSent(request: TradeRequest, userId: Int, isBuyer: Boolean = false) {
        viewModelScope.launch {
            try {
                val response = repository.markTradeSent(request.request_id, userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    // Other user: if I'm the buyer, other is the seller (requester_name in sent tab)
                    //             if I'm the seller, other is the buyer
                    val otherUserId   = if (isBuyer) request.buyer_id else request.buyer_id
                    val otherUserName = request.requester_name ?: request.requester_username ?: "Trader"

                    markSentState.postValue(TradeRequestState(
                        success       = true,
                        message       = response.body()?.message ?: "Marked as sent!",
                        requestId     = request.request_id,
                        otherUserId   = otherUserId,
                        otherUserName = otherUserName
                    ))

                    if (isBuyer) loadSentRequests(userId) else loadReceivedRequests(userId)
                } else {
                    markSentState.postValue(TradeRequestState(
                        success   = false,
                        message   = response.body()?.message ?: "Failed",
                        requestId = request.request_id
                    ))
                }
            } catch (e: Exception) {
                markSentState.postValue(TradeRequestState(
                    success   = false,
                    message   = "Error: ${e.message}",
                    requestId = request.request_id
                ))
            }
        }
    }
}