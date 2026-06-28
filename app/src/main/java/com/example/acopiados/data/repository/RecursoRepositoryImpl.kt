package com.example.acopiados.data.repository

import android.util.Log
import com.example.acopiados.data.mappers.toDomain
import com.example.acopiados.data.network.RecursoApiService
import com.example.acopiados.data.network.dto.RecursoDto
import com.example.acopiados.domain.model.Recurso
import com.example.acopiados.domain.repository.RecursoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class RecursoRepositoryImpl @Inject constructor(
    private val api: RecursoApiService,
) : RecursoRepository {

    private val _recursos = MutableStateFlow<List<Recurso>>(emptyList())

    override fun getAll(): Flow<List<Recurso>> = _recursos.asStateFlow()

    override suspend fun getRecursosByCentro(centroId: Long): List<Recurso> {
        return try {
            api.getByCentro(centroId).map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("RecursoRepo", "Error al obtener recursos por centro: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun sincronizar() {
        try {
            val response = api.getAll()
            _recursos.value = response.map { it.toDomain() }
        } catch (e: Exception) {
            Log.e("RecursoRepo", "Error al sincronizar: ${e.message}", e)
        }
    }

    override suspend fun create(recurso: Recurso) {
        val catId = when (recurso.categoria.lowercase()) {
            "alimentos no perecederos", "alimentos", "comida" -> 1L
            "ropa y abrigo", "ropa", "abrigo" -> 2L
            "artículos de higiene", "articulos de higiene", "higiene" -> 3L
            "medicamentos e insumos médicos", "medicamentos", "salud", "botiquin" -> 4L
            "herramientas y construcción", "herramientas" -> 5L
            "agua y bebidas", "agua" -> 6L
            else -> 1L
        }
        try {
            api.create(
                RecursoDto(
                    id = recurso.id,
                    nombre = recurso.nombre,
                    cantidad = recurso.cantidad,
                    tipo = recurso.categoria,
                    iconName = recurso.iconName,
                    centroNombre = null
                )
            )
            sincronizar() // Refresh list
        } catch (e: Exception) {
            Log.e("RecursoRepo", "Error al crear: ${e.message}", e)
        }
    }

    override suspend fun delete(recurso: Recurso) {
        try {
            api.delete(recurso.id)
            sincronizar() // Refresh list
        } catch (e: Exception) {
            Log.e("RecursoRepo", "Error al eliminar: ${e.message}", e)
        }
    }
}
