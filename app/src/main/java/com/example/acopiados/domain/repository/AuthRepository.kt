package com.example.acopiados.domain.repository

import com.example.acopiados.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>
    suspend fun login(email: String, password: String): Boolean
    suspend fun register(name: String, email: String, password: String, rut: String): Boolean
    suspend fun logout()
    suspend fun getCurrentUser(): User?
    suspend fun updateProfile(email: String?, telefono: String?): User?
    suspend fun forgotPassword(email: String): Boolean
}
