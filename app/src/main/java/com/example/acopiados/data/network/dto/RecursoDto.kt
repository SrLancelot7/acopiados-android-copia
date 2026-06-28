package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class RecursoDto(
    @SerializedName("recurso_id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("cantidad") val cantidad: Int,
    @SerializedName("tipo") val tipo: String?,
    @SerializedName("icon_name") val iconName: String?,
    @SerializedName("centro_nombre") val centroNombre: String?
)
