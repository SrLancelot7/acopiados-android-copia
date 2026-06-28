package com.example.acopiados.ui.publicaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.data.network.PublicacionApiService
import com.example.acopiados.data.network.dto.CreateAidRequestDto
import com.example.acopiados.data.network.dto.CreateDonationDto
import com.example.acopiados.domain.model.Publicacion
import com.example.acopiados.domain.repository.PublicacionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicacionViewModel @Inject constructor(
    private val repo: PublicacionRepository,
    private val api: PublicacionApiService
) : ViewModel() {

    private val _posts = MutableStateFlow<List<Publicacion>>(emptyList())
    val posts: StateFlow<List<Publicacion>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _donacionEnviada = MutableStateFlow(false)
    val donacionEnviada: StateFlow<Boolean> = _donacionEnviada.asStateFlow()

    private val _solicitudEnviada = MutableStateFlow(false)
    val solicitudEnviada: StateFlow<Boolean> = _solicitudEnviada.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarPosts(centroId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _posts.value = repo.getPostsByCenter(centroId)
            } catch (e: Exception) {
                _error.value = "No se pudieron cargar las publicaciones"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun comentar(postId: Long, body: String) {
        viewModelScope.launch {
            try {
                val nuevo = repo.addComment(postId, body)
                _posts.value = _posts.value.map { post ->
                    if (post.id == postId)
                        post.copy(comentarios = post.comentarios + nuevo)
                    else post
                }
            } catch (e: Exception) {
                _error.value = "No se pudo publicar el comentario"
            }
        }
    }

    fun enviarDonacion(collectionCenterId: Long, articulos: List<com.example.acopiados.ui.ArticuloSolicitud>, details: String) {
        viewModelScope.launch {
            try {
                val recursos = articulos.map {
                    com.example.acopiados.data.network.dto.SolicitudRecursoDto(
                        recursoId = it.recursoId,
                        cantidad = it.cantidad
                    )
                }
                api.createDonation(
                    com.example.acopiados.data.network.dto.CreateDonationDto(
                        collectionCenterId = collectionCenterId,
                        recursos = recursos,
                        details = details
                    )
                )
                _donacionEnviada.value = true
            } catch (e: Exception) {
                _error.value = "No se pudo enviar la donación: ${e.message}"
            }
        }
    }

    fun enviarSolicitud(collectionCenterId: Long, articulos: List<com.example.acopiados.ui.ArticuloSolicitud>, details: String) {
        viewModelScope.launch {
            try {
                val recursos = articulos.map { 
                    com.example.acopiados.data.network.dto.SolicitudRecursoDto(
                        recursoId = it.recursoId,
                        cantidad = it.cantidad
                    )
                }
                api.createAidRequest(
                    com.example.acopiados.data.network.dto.CreateAidRequestDto(
                        collectionCenterId = collectionCenterId,
                        recursos = recursos,
                        details = details
                    )
                )
                _solicitudEnviada.value = true
            } catch (e: Exception) {
                _error.value = "No se pudo enviar la solicitud: ${e.message}"
            }
        }
    }

    fun resetDonacion() { _donacionEnviada.value = false }
    fun resetSolicitud() { _solicitudEnviada.value = false }
    fun clearError() { _error.value = null }
}
