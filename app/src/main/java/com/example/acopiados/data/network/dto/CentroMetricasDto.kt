package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class CentroMetricasDto(
    @SerializedName("collection_center_id") val centroId: Long,
    @SerializedName("publications") val publicaciones: Long = 0,
    @SerializedName("comments") val comentarios: Long = 0,
    @SerializedName("donations") val donaciones: Long = 0,
    @SerializedName("aid_requests") val solicitudes: Long = 0,
    @SerializedName("subscriptions") val suscripciones: Long = 0,
    @SerializedName("campaigns") val campanas: Long = 0,
    @SerializedName("operations") val operaciones: Long = 0,
    @SerializedName("reactions") val reacciones: Long = 0,
)
