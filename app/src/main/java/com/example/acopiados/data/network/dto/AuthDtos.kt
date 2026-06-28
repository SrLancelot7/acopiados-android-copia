package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class LoginDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class LoginResponseDto(
    @SerializedName("token") val token: String,
)

data class RegisterDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    @SerializedName("rut") val rut: String?,
)

data class UserDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String?,
    @SerializedName("centro_acopio_id") val centroAcopioId: Long?,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("donaciones_count") val donacionesCount: Int = 0,
    @SerializedName("solicitudes_count") val solicitudesCount: Int = 0,
)

data class UpdateProfileDto(
    @SerializedName("email") val email: String?,
    @SerializedName("telefono") val telefono: String?,
)

data class ForgotPasswordDto(
    @SerializedName("email") val email: String,
)

data class MessageResponseDto(
    @SerializedName("message") val message: String,
)
