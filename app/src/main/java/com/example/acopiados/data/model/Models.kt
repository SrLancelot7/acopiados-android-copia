package com.example.acopiados.data.model

import com.google.gson.annotations.SerializedName

// 1. UBICACIONES
data class Region(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String
)

data class Provincia(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("region_codigo") val regionCodigo: String
)

data class Comuna(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("provincia_codigo") val provinciaCodigo: String
)

// 2. SEGURIDAD
data class Rol(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String
)

// 3. USUARIOS
data class Usuario(
    @SerializedName("rut") val rut: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("rol_id") val rolId: Int
)

// 4. ENTIDADES CORE
data class CentroAcopio(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("capacidad") val capacidad: Int? = null,
    @SerializedName("rubro") val rubro: String? = null,
    @SerializedName("organizacion") val organizacion: String? = null,
    @SerializedName("direccion") val direccion: String? = null,
    @SerializedName("estado") val estado: String? = null,
    @SerializedName("latitud") val latitud: Double? = null,
    @SerializedName("longitud") val longitud: Double? = null,
    @SerializedName("descripcion") val descripcion: String? = null,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("horario") val horario: String? = null,
)

data class Campana(
    @SerializedName("id") val id: Int,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("fecha_inicio") val fechaInicio: String,
    @SerializedName("fecha_termino") val fechaTermino: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("centro_acopio_id") val centroAcopioId: Int
)

// 5. RECURSOS
data class TipoRecurso(
    @SerializedName("id") val id: Int,
    @SerializedName("tipo") val tipo: String,
    @SerializedName("cantidad") val cantidad: Int
)

data class Recurso(
    @SerializedName("id") val id: Int,
    @SerializedName("tipo_recurso_id") val tipoRecursoId: Int
)

// 7. COMUNICACIÓN
data class TipoContenido(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String
)

data class Publicacion(
    @SerializedName("id") val id: Int,
    @SerializedName("fecha_publicacion") val fechaPublicacion: String,
    @SerializedName("contenido") val contenido: String,
    @SerializedName("autor") val autor: String,
    @SerializedName("comentario") val comentario: String?,
    @SerializedName("tipo_contenido_id") val tipoContenidoId: Int,
    @SerializedName("usuario_rut") val usuarioRut: String,
    @SerializedName("centro_acopio_id") val centroAcopioId: Int
)

data class Reaccion(
    @SerializedName("usuario_rut") val usuarioRut: String,
    @SerializedName("publicacion_id") val publicacionId: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("tipo_reaccion") val tipoReaccion: String
)

// 8. ASOCIATIVAS
data class Solicitud(
    @SerializedName("id") val id: Int,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("usuario_rut") val usuarioRut: String,
    @SerializedName("recurso_id") val recursoId: Int
)

data class Donacion(
    @SerializedName("id") val id: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("usuario_rut") val usuarioRut: String,
    @SerializedName("centro_acopio_id") val centroAcopioId: Int,
    @SerializedName("recurso_id") val recursoId: Int
)

data class Ticket(
    @SerializedName("id") val id: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("usuario_rut") val usuarioRut: String,
    @SerializedName("centro_acopio_id") val centroAcopioId: Int
)
