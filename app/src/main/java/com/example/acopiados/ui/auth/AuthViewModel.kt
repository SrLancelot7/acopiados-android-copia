package com.example.acopiados.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.domain.model.User
import com.example.acopiados.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _forgotPasswordSuccess = MutableStateFlow(false)
    val forgotPasswordSuccess: StateFlow<Boolean> = _forgotPasswordSuccess.asStateFlow()

    val isLoggedIn = authRepository.isLoggedIn

    init {
        fetchUser()
    }

    fun fetchUser() {
        viewModelScope.launch {
            try {
                val user = authRepository.getCurrentUser()
                if (user != null) {
                    _user.value = user
                } else {
                    // Si el servidor devuelve null o hay error 401 (gestionado en repo), deslogueamos
                    logout()
                }
            } catch (e: Exception) {
                logout()
            }
        }
    }

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val success = authRepository.login(email, password)
            if (success) {
                fetchUser()
                _authState.value = AuthState.Success
            } else {
                _authState.value = AuthState.Error("Credenciales inválidas")
            }
        }
    }

    fun register(name: String, email: String, password: String, rut: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val success = authRepository.register(name, email, password, rut)
                if (success) {
                    fetchUser()
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Error al registrar usuario")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error al registrar usuario")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _user.value = null
            _authState.value = AuthState.Idle
        }
    }

    fun updateProfile(email: String?, telefono: String?) {
        viewModelScope.launch {
            val updated = authRepository.updateProfile(email, telefono)
            if (updated != null) _user.value = updated
        }
    }

    fun forgotPassword(email: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                authRepository.forgotPassword(email)
                _forgotPasswordSuccess.value = true
                _authState.value = AuthState.Idle
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "No se pudo enviar el enlace")
            }
        }
    }

    fun resetForgotPassword() {
        _forgotPasswordSuccess.value = false
        _authState.value = AuthState.Idle
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    object Success : AuthState
    data class Error(val message: String) : AuthState
}
