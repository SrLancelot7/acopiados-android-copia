package com.example.acopiados.data.model

import com.google.gson.annotations.SerializedName

// POST /api/login — Laravel espera email + password
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Respuesta de login: { "token": "..." }
// Respuesta de register: { "user": {...}, "token": "..." }
// user es nullable porque login no lo devuelve
data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UsuarioApi? = null
)

data class UsuarioApi(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String?,
    @SerializedName("centro_acopio_id") val centroAcopioId: Long?
)

// POST /api/register — Laravel espera name + email + password
data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)
