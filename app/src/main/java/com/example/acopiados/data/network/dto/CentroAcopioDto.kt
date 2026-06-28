package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class CentroAcopioDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rubro") val rubro: String?,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("capacidad") val capacidad: Int?,
    @SerializedName("estado") val estado: String,
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("horario") val horario: String?,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("recursos") val recursos: List<RecursoDto>? = null
)
