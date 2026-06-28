package com.example.acopiados.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "centros_acopio")
data class CentroAcopioEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val rubro: String?,
    val direccion: String,
    val capacidad: Int?,
    val estado: String,
    val latitud: Double,
    val longitud: Double,
    val telefono: String?,
    val horario: String?,
    val descripcion: String?
)
