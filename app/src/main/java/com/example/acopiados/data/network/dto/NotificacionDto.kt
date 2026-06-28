package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class NotificacionDto(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String?,
    @SerializedName("data") val data: Map<String, String?>,
    @SerializedName("read_at") val readAt: String?
) {
    val isRead get() = readAt != null
    val title get() = data["title"] ?: data["titulo"] ?: "Notificación"
    val body  get() = data["message"] ?: data["body"] ?: data["mensaje"] ?: ""
}
