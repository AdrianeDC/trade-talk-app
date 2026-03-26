package com.example.showcaseapp.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcaseapp.data.Conversation
import com.example.showcaseapp.data.Message
import com.example.showcaseapp.data.SendMessageRequest
import com.example.showcaseapp.repository.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MessagesViewModel : ViewModel() {

    private val repository = AppRepository()

    val conversations = MutableLiveData<List<Conversation>>()
    val messages = MutableLiveData<List<Message>>()
    val messageSent = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()
    val isLoading = MutableLiveData<Boolean>()

    fun loadConversations(userId: Int) {
        viewModelScope.launch {
            try {
                Log.d("ChatDebug", "loadConversations called userId=$userId")
                val response = repository.getConversations(userId)
                Log.d("ChatDebug", "response code=${response.code()} success=${response.body()?.success}")
                Log.d("ChatDebug", "conversations count=${response.body()?.conversations?.size}")
                if (response.isSuccessful && response.body()?.success == true) {
                    conversations.postValue(response.body()?.conversations ?: emptyList())
                } else {
                    Log.d("ChatDebug", "response body=${response.errorBody()?.string()}")
                    conversations.postValue(emptyList())
                }
            } catch (e: Exception) {
                Log.d("ChatDebug", "loadConversations exception: ${e.message}")
                errorMessage.postValue("Error: ${e.message}")
            }
        }
    }

    fun loadMessages(userId: Int, otherId: Int, listingId: Int = 0) {
        viewModelScope.launch {
            try {
                Log.d("ChatDebug", "loadMessages called userId=$userId otherId=$otherId")
                val response = repository.getMessages(userId, otherId)
                Log.d("ChatDebug", "messages code=${response.code()} success=${response.body()?.success} count=${response.body()?.messages?.size}")
                if (response.isSuccessful && response.body()?.success == true) {
                    messages.postValue(response.body()?.messages ?: emptyList())
                }
            } catch (e: Exception) {
                Log.d("ChatDebug", "loadMessages exception: ${e.message}")
                errorMessage.postValue("Error: ${e.message}")
            }
        }
    }

    fun sendMessage(senderId: Int, receiverId: Int, listingId: Int = 0, text: String) {
        viewModelScope.launch {
            try {
                Log.d("ChatDebug", "sendMessage senderId=$senderId receiverId=$receiverId text=$text")
                val response = repository.sendMessage(
                    SendMessageRequest(senderId, receiverId, text)
                )
                Log.d("ChatDebug", "sendMessage response success=${response.body()?.success} message=${response.body()?.message}")
                if (response.isSuccessful && response.body()?.success == true) {
                    messageSent.postValue(true)
                    loadMessages(senderId, receiverId)
                } else {
                    messageSent.postValue(false)
                }
            } catch (e: Exception) {
                Log.d("ChatDebug", "sendMessage exception: ${e.message}")
                errorMessage.postValue("Error: ${e.message}")
            }
        }
    }

    fun markRead(userId: Int, otherId: Int, listingId: Int = 0) {
        // mark-as-read is handled server-side inside get_dm_messages.php on every fetch
    }

    fun startPolling(userId: Int, otherId: Int, listingId: Int = 0) {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                loadMessages(userId, otherId)
            }
        }
    }
}