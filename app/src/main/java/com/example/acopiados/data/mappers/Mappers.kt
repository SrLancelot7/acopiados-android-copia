package com.example.acopiados.data.mappers

import com.example.acopiados.data.local.CentroAcopioEntity
import com.example.acopiados.data.network.dto.CentroAcopioDto
import com.example.acopiados.data.network.dto.CentroMetricasDto
import com.example.acopiados.data.network.dto.RecursoDto
import com.example.acopiados.data.network.dto.UserDto
import com.example.acopiados.domain.model.*

// DTO -> Domain (API Response -> UI)
fun UserDto.toDomain(): User = User(
    id = this.id,
    name = this.name,
    email = this.email,
    role = this.role,
    centroAcopioId = this.centroAcopioId,
    telefono = this.telefono,
    donacionesCount = this.donacionesCount,
    solicitudesCount = this.solicitudesCount,
)

fun CentroAcopioDto.toDomain(): CentroAcopio = CentroAcopio(
    id = this.id,
    nombre = this.nombre,
    tipo = this.rubro ?: "Comunitario",
    ubicacion = this.direccion,
    capacidad = this.capacidad,
    estado = when (this.estado.lowercase()) {
        "receiving", "abierto" -> EstadoCentro.ABIERTO
        "almost_full", "lleno" -> EstadoCentro.LLENO
        "closed", "cerrado" -> EstadoCentro.CERRADO
        else -> EstadoCentro.ABIERTO
    },
    latitud = this.latitud,
    longitud = this.longitud,
    telefono = this.telefono,
    horario = this.horario,
    descripcion = this.descripcion
)

fun CentroMetricasDto.toDomain(): CentroMetricas = CentroMetricas(
    centroId = this.centroId,
    publicaciones = this.publicaciones,
    comentarios = this.comentarios,
    donaciones = this.donaciones,
    solicitudes = this.solicitudes,
    suscripciones = this.suscripciones,
    campanas = this.campanas,
    operaciones = this.operaciones,
    reacciones = this.reacciones,
)

// DTO -> Entity (API Response -> Room cache)
fun CentroAcopioDto.toEntity(): CentroAcopioEntity = CentroAcopioEntity(
    id = this.id,
    nombre = this.nombre,
    rubro = this.rubro,
    direccion = this.direccion,
    capacidad = this.capacidad,
    estado = this.estado,
    latitud = this.latitud,
    longitud = this.longitud,
    telefono = this.telefono,
    horario = this.horario,
    descripcion = this.descripcion
)

// Entity -> Domain (Room cache -> UI)
fun CentroAcopioEntity.toDomain(): CentroAcopio = CentroAcopio(
    id = this.id,
    nombre = this.nombre,
    tipo = this.rubro ?: "Comunitario",
    ubicacion = this.direccion,
    capacidad = this.capacidad,
    estado = when (this.estado.lowercase()) {
        "receiving", "abierto" -> EstadoCentro.ABIERTO
        "almost_full", "lleno" -> EstadoCentro.LLENO
        "closed", "cerrado" -> EstadoCentro.CERRADO
        else -> EstadoCentro.ABIERTO
    },
    latitud = this.latitud,
    longitud = this.longitud,
    telefono = this.telefono,
    horario = this.horario,
    descripcion = this.descripcion
)

fun RecursoDto.toDomain(): Recurso = Recurso(
    id = this.id,
    nombre = this.nombre,
    categoria = this.tipo ?: "General",
    cantidad = this.cantidad,
    centrosDisponibles = 0,
    iconName = this.iconName ?: "inventory",
    centroNombre = this.centroNombre ?: ""
)
