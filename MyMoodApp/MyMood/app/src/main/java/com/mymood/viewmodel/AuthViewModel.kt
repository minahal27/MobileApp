package com.mymood.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mymood.security.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authManager: AuthManager
) : ViewModel() {

    private val _hasPassword = MutableStateFlow(false)
    val hasPassword: StateFlow<Boolean> = _hasPassword.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            _hasPassword.value = authManager.hasPassword.first()
        }
    }

    fun setPassword(password: String) {
        if (password.length < 4) {
            _authState.value = AuthState.Error("Password must be at least 4 characters")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Working
            authManager.setPassword(password.toCharArray())
            _hasPassword.value = true
            _authState.value = AuthState.Success
        }
    }

    fun login(password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Working
            val ok = authManager.verifyPassword(password.toCharArray())
            _authState.value = if (ok) AuthState.Success else AuthState.WrongPassword
        }
    }

    fun changePassword(old: String, new: String) {
        if (new.length < 4) {
            _authState.value = AuthState.Error("Password must be at least 4 characters")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Working
            val ok = authManager.verifyPassword(old.toCharArray())
            if (!ok) {
                _authState.value = AuthState.WrongPassword
                return@launch
            }
            authManager.setPassword(new.toCharArray())
            _authState.value = AuthState.Success
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    data object Idle : AuthState()
    data object Working : AuthState()
    data object Success : AuthState()
    data object WrongPassword : AuthState()
    data class Error(val message: String) : AuthState()
}
