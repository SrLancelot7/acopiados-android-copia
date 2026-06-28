package com.example.acopiados.data.repository

import com.example.acopiados.data.local.SessionManager
import com.example.acopiados.data.mappers.toDomain
import com.example.acopiados.data.network.AuthApiService
import com.example.acopiados.data.network.dto.ForgotPasswordDto
import com.example.acopiados.data.network.dto.LoginDto
import com.example.acopiados.data.network.dto.RegisterDto
import com.example.acopiados.data.network.dto.UpdateProfileDto
import com.example.acopiados.domain.model.User
import com.example.acopiados.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override val isLoggedIn: Flow<Boolean> =
        sessionManager.authToken.map { !it.isNullOrEmpty() }

    override suspend fun login(email: String, password: String): Boolean {
        return try {
            val response = authApiService.login(LoginDto(email, password))
            if (response.token.isNotBlank()) {
                sessionManager.saveToken(response.token)
                true
            } else false
        } catch (_: Exception) { false }
    }

    override suspend fun register(name: String, email: String, password: String, rut: String): Boolean {
        return try {
            val response = authApiService.register(
                RegisterDto(name, email, password, password, rut)
            )
            if (response.token.isNotBlank()) {
                sessionManager.saveToken(response.token)
                true
            } else false
        } catch (e: retrofit2.HttpException) {
            throw Exception(parseValidationErrors(e))
        } catch (_: java.io.IOException) {
            throw Exception("Error de conexión. Verifica tu internet.")
        }
    }

    private fun parseValidationErrors(e: retrofit2.HttpException): String {
        return try {
            val body = e.response()?.errorBody()?.string() ?: return "Error al registrar (${e.code()})"
            val json = org.json.JSONObject(body)
            if (json.has("errors")) {
                val errors = json.getJSONObject("errors")
                errors.keys().asSequence().flatMap { key ->
                    val arr = errors.getJSONArray(key)
                    (0 until arr.length()).map { arr.getString(it) }
                }.joinToString("\n")
            } else {
                json.optString("message", "Error al registrar (${e.code()})")
            }
        } catch (_: Exception) { "Error al registrar (${e.code()})" }
    }

    override suspend fun logout() {
        try { authApiService.logout() } catch (_: Exception) {}
        sessionManager.clearSession()
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            authApiService.getCurrentUser().toDomain()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun updateProfile(email: String?, telefono: String?): User? {
        return try {
            authApiService.updateProfile(UpdateProfileDto(email, telefono)).toDomain()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun forgotPassword(email: String): Boolean {
        return try {
            authApiService.forgotPassword(ForgotPasswordDto(email))
            true
        } catch (e: retrofit2.HttpException) {
            val message = when (e.code()) {
                422 -> "No encontramos una cuenta con ese correo."
                429 -> "Demasiados intentos. Espera un momento antes de reintentar."
                500 -> "Error del servidor al enviar el correo. Intenta más tarde."
                else -> "Error al enviar el correo (${e.code()})."
            }
            throw Exception(message)
        } catch (_: java.io.IOException) {
            throw Exception("Error de conexión. Verifica tu internet e intenta de nuevo.")
        }
    }
}
