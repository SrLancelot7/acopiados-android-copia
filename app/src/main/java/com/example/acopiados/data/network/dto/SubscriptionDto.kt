package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class SubscriptionDto(
    @SerializedName("id") val id: Long,
    @SerializedName("collection_center_id") val centroId: Long?,
    @SerializedName("centro_acopio_id") val centroAcopioId: Long?
) {
    val resolvedCentroId: Long get() = centroId ?: centroAcopioId ?: 0L
}
