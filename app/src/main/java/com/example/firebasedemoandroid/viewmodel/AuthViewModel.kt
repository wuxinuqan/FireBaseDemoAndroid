package com.example.firebasedemoandroid.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasedemoandroid.FirebaseManager
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: String? = null,
    val error: String? = null,
    val email: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseManager.getAuth()

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val user = auth.currentUser
        _authState.value = AuthState(
            isLoggedIn = user != null,
            user = user?.email,
            email = user?.email
        )
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)

            try {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        _authState.value = AuthState(
                            isLoading = false,
                            isLoggedIn = true,
                            user = email,
                            email = email
                        )
                    }
                    .addOnFailureListener { exception ->
                        val error = if (exception is FirebaseAuthException) {
                            when (exception.errorCode) {
                                "EMAIL_ALREADY_IN_USE" -> "该邮箱已被注册"
                                "WEAK_PASSWORD" -> "密码强度不够"
                                "INVALID_EMAIL" -> "邮箱格式不正确"
                                "TOO_MANY_ATTEMPTS_TRY_LATER" -> "尝试次数过多，请稍后再试"
                                "USER_NOT_FOUND" -> "用户不存在"
                                "WRONG_PASSWORD" -> "密码错误"
                                else -> "注册失败: ${exception.message}"
                            }
                        } else {
                            "注册失败: ${exception.javaClass.simpleName} - ${exception.message}"
                        }
                        _authState.value = _authState.value.copy(
                            isLoading = false,
                            error = error
                        )
                    }
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = e.message ?: "注册失败"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)

            try {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        _authState.value = AuthState(
                            isLoading = false,
                            isLoggedIn = true,
                            user = email,
                            email = email
                        )
                    }
                    .addOnFailureListener { exception ->
                        val error = if (exception is FirebaseAuthException) {
                            when (exception.errorCode) {
                                "INVALID_EMAIL" -> "邮箱格式不正确"
                                "USER_DISABLED" -> "该账户已被禁用"
                                "USER_NOT_FOUND" -> "用户不存在"
                                "WRONG_PASSWORD" -> "密码错误"
                                "TOO_MANY_ATTEMPTS_TRY_LATER" -> "尝试次数过多，请稍后再试"
                                else -> "登录失败: ${exception.message}"
                            }
                        } else {
                            "登录失败: ${exception.javaClass.simpleName} - ${exception.message}"
                        }
                        _authState.value = _authState.value.copy(
                            isLoading = false,
                            error = error
                        )
                    }
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = e.message ?: "登录失败"
                )
            }
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState()
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}