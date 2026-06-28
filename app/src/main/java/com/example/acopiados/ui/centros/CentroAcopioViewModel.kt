package com.example.acopiados.ui.centros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.domain.model.CentroAcopio
import com.example.acopiados.domain.model.CentroMetricas
import com.example.acopiados.domain.model.Recurso
import com.example.acopiados.domain.repository.CentroAcopioRepository
import com.example.acopiados.domain.repository.RecursoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CentroDetalleUiState {
    object Loading : CentroDetalleUiState
    data class Success(val data: CentroAcopio) : CentroDetalleUiState
    data class Error(val message: String) : CentroDetalleUiState
}

sealed interface CentroMetricasUiState {
    object Loading : CentroMetricasUiState
    data class Success(val data: CentroMetricas) : CentroMetricasUiState
    data class Error(val message: String) : CentroMetricasUiState
}

@HiltViewModel
class CentroAcopioViewModel @Inject constructor(
    private val centroRepository: CentroAcopioRepository,
    private val recursoRepository: RecursoRepository
) : ViewModel() {

    val centros: StateFlow<List<CentroAcopio>> = centroRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recursos: StateFlow<List<Recurso>> = recursoRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _recursosPorCentro = MutableStateFlow<List<Recurso>>(emptyList())
    val recursosPorCentro: StateFlow<List<Recurso>> = _recursosPorCentro.asStateFlow()

    private val _centroDetalle = MutableStateFlow<CentroDetalleUiState>(CentroDetalleUiState.Loading)
    val centroDetalle: StateFlow<CentroDetalleUiState> = _centroDetalle.asStateFlow()

    private val _metricas = MutableStateFlow<CentroMetricasUiState>(CentroMetricasUiState.Loading)
    val metricas: StateFlow<CentroMetricasUiState> = _metricas.asStateFlow()

    init {
        sincronizar()
    }

    fun sincronizar() {
        viewModelScope.launch {
            centroRepository.sincronizar()
            recursoRepository.sincronizar()
        }
    }

    fun cargarRecursosPorCentro(id: Long) {
        viewModelScope.launch {
            _recursosPorCentro.value = recursoRepository.getRecursosByCentro(id)
        }
    }

    fun obtenerDetalle(id: Long) {
        _centroDetalle.value = CentroDetalleUiState.Loading
        viewModelScope.launch {
            try {
                val centro = centroRepository.getById(id)
                _centroDetalle.value = CentroDetalleUiState.Success(centro)
            } catch (e: Exception) {
                _centroDetalle.value = CentroDetalleUiState.Error(e.message ?: "Error al cargar los detalles del centro")
            }
        }
    }

    fun obtenerMetricas(id: Long) {
        _metricas.value = CentroMetricasUiState.Loading
        viewModelScope.launch {
            try {
                val metricasCentro = centroRepository.getMetricas(id)
                _metricas.value = CentroMetricasUiState.Success(metricasCentro)
            } catch (e: Exception) {
                _metricas.value = CentroMetricasUiState.Error(e.message ?: "No se pudieron cargar las metricas")
            }
        }
    }
}
