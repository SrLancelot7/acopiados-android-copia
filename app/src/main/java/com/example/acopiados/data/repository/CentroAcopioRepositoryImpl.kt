package com.example.acopiados.data.repository

import android.util.Log
import com.example.acopiados.data.local.CentroAcopioDao
import com.example.acopiados.data.local.CentroAcopioEntity
import com.example.acopiados.data.mappers.toDomain
import com.example.acopiados.data.mappers.toEntity
import com.example.acopiados.data.network.CentroAcopioApiService
import com.example.acopiados.data.network.dto.CentroAcopioDto
import com.example.acopiados.domain.model.CentroAcopio
import com.example.acopiados.domain.model.CentroMetricas
import com.example.acopiados.domain.repository.CentroAcopioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

import com.example.acopiados.domain.model.EstadoCentro

@Singleton
class CentroAcopioRepositoryImpl @Inject constructor(
    private val api: CentroAcopioApiService,
    private val dao: CentroAcopioDao,
) : CentroAcopioRepository {

    private val _centros = MutableStateFlow<List<CentroAcopio>>(emptyList())

    override fun getAll(): Flow<List<CentroAcopio>> = _centros.asStateFlow()

    override suspend fun getById(id: Long): CentroAcopio {
        return api.getById(id).toDomain()
    }

    override suspend fun getMetricas(id: Long): CentroMetricas {
        return api.getMetrics(id).toDomain()
    }

    override suspend fun sincronizar() {
        try {
            val response = api.getAll()
            val domainList = response.map { it.toDomain() }
            _centros.value = domainList
            // Guardar en caché local (Room)
            dao.deleteAll()
            dao.insertAll(response.map { it.toEntity() })
        } catch (e: Exception) {
            Log.e("CentroAcopioRepo", "Error al sincronizar: ${e.message}", e)
            // Si falla la red, cargar desde caché local
            val cached = dao.getAll()
            if (cached.isNotEmpty()) {
                _centros.value = cached.map { it.toDomain() }
            }
        }
    }

    override suspend fun create(centro: CentroAcopio) {
        try {
            api.create(
                CentroAcopioDto(
                    id = centro.id,
                    nombre = centro.nombre,
                    rubro = centro.tipo,
                    direccion = centro.ubicacion,
                    capacidad = centro.capacidad,
                    estado = when (centro.estado) {
                        EstadoCentro.ABIERTO -> "receiving"
                        EstadoCentro.LLENO -> "almost_full"
                        EstadoCentro.CERRADO -> "closed"
                    },
                    latitud = centro.latitud,
                    longitud = centro.longitud,
                    telefono = centro.telefono,
                    horario = centro.horario,
                    descripcion = centro.descripcion
                )
            )
            sincronizar() // Refresh list
        } catch (e: Exception) {
            Log.e("CentroAcopioRepo", "Error al crear: ${e.message}", e)
        }
    }

    override suspend fun delete(centro: CentroAcopio) {
        try {
            api.delete(centro.id)
            sincronizar() // Refresh list
        } catch (e: Exception) {
            Log.e("CentroAcopioRepo", "Error al eliminar: ${e.message}", e)
        }
    }
}
