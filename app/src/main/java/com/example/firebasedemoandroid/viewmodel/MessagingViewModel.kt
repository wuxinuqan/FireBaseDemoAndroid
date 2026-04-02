package com.example.firebasedemoandroid.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasedemoandroid.FirebaseManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class MessagingState(
    val isLoading: Boolean = false,
    val token: String? = null,
    val isSubscribed: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class MessagingViewModel(application: Application) : AndroidViewModel(application) {

    private val messaging = FirebaseManager.getMessaging()

    private val _messagingState = MutableStateFlow(MessagingState())
    val messagingState: StateFlow<MessagingState> = _messagingState.asStateFlow()

    fun getToken() {
        viewModelScope.launch {
            _messagingState.value = _messagingState.value.copy(isLoading = true, error = null)

            try {
                val token = messaging.token.await()
                Log.d("FCM", "Token: $token")

                _messagingState.value = MessagingState(
                    isLoading = false,
                    token = token
                )
            } catch (e: Exception) {
                _messagingState.value = _messagingState.value.copy(
                    isLoading = false,
                    error = e.message ?: "获取FCM token失败"
                )
            }
        }
    }

    fun subscribeToTopic(topic: String) {
        viewModelScope.launch {
            _messagingState.value = _messagingState.value.copy(isLoading = true, error = null)

            try {
                messaging.subscribeToTopic(topic).await()
                Log.d("FCM", "Subscribed to topic: $topic")

                _messagingState.value = MessagingState(
                    isLoading = false,
                    isSubscribed = true,
                    successMessage = "成功订阅主题: $topic"
                )
            } catch (e: Exception) {
                _messagingState.value = _messagingState.value.copy(
                    isLoading = false,
                    error = e.message ?: "订阅主题失败"
                )
            }
        }
    }

    fun unsubscribeFromTopic(topic: String) {
        viewModelScope.launch {
            _messagingState.value = _messagingState.value.copy(isLoading = true, error = null)

            try {
                messaging.unsubscribeFromTopic(topic).await()
                Log.d("FCM", "Unsubscribed from topic: $topic")

                _messagingState.value = MessagingState(
                    isLoading = false,
                    isSubscribed = false,
                    successMessage = "成功取消订阅主题: $topic"
                )
            } catch (e: Exception) {
                _messagingState.value = _messagingState.value.copy(
                    isLoading = false,
                    error = e.message ?: "取消订阅主题失败"
                )
            }
        }
    }

    fun clearMessages() {
        _messagingState.value = _messagingState.value.copy(
            error = null,
            successMessage = null
        )
    }
}