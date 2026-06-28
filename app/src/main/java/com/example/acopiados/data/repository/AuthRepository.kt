package com.example.acopiados.data.repository

import com.example.acopiados.data.local.SessionManager
import com.example.acopiados.data.model.LoginRequest
import com.example.acopiados.data.model.LoginResponse
import com.example.acopiados.data.model.RegisterRequest
import com.example.acopiados.data.network.ApiService
import com.example.acopiados.ui.common.NetworkResult
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
) {
    suspend fun login(request: LoginRequest): NetworkResult<LoginResponse> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveToken(body.token)
                NetworkResult.Success(body)
            } else {
                NetworkResult.Error("Error en el login: ${response.code()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun register(request: RegisterRequest): NetworkResult<LoginResponse> {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveToken(body.token)
                NetworkResult.Success(body)
            } else {
                NetworkResult.Error("Error en el registro: ${response.code()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun logout(): NetworkResult<Unit> {
        return try {
            apiService.logout()
            sessionManager.clearSession()
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession()
            NetworkResult.Success(Unit)
        }
    }

    suspend fun isUserLoggedIn(): Boolean {
        return !sessionManager.authToken.first().isNullOrEmpty()
    }
}
