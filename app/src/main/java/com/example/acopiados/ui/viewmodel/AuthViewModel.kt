package com.example.acopiados.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.data.model.LoginRequest
import com.example.acopiados.data.model.LoginResponse
import com.example.acopiados.data.model.RegisterRequest
import com.example.acopiados.data.repository.AuthRepository
import com.example.acopiados.ui.common.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _loginState = MutableStateFlow<NetworkResult<LoginResponse>?>(null)
    val loginState: StateFlow<NetworkResult<LoginResponse>?> = _loginState

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            _isLoggedIn.value = repository.isUserLoggedIn()
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = NetworkResult.Loading
            val result = repository.login(LoginRequest(email, password))
            _loginState.value = result
            if (result is NetworkResult.Success) {
                _isLoggedIn.value = true
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = NetworkResult.Loading
            val result = repository.register(RegisterRequest(name, email, password))
            _loginState.value = result
            if (result is NetworkResult.Success) {
                _isLoggedIn.value = true
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _isLoggedIn.value = false
            _loginState.value = null
        }
    }

    fun clearError() {
        if (_loginState.value is NetworkResult.Error) {
            _loginState.value = null
        }
    }
}
