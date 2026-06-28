package com.example.acopiados.ui.centros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acopiados.domain.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val repository: SubscriptionRepository
) : ViewModel() {

    private val _isSubscribed = MutableStateFlow(false)
    val isSubscribed: StateFlow<Boolean> = _isSubscribed.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun checkSubscription(centroId: Long) {
        viewModelScope.launch {
            try {
                val ids = repository.getSubscribedCentroIds()
                _isSubscribed.value = centroId in ids
            } catch (_: Exception) {}
        }
    }

    fun toggleSubscription(centroId: Long) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (_isSubscribed.value) {
                    repository.unsubscribe(centroId)
                    _isSubscribed.value = false
                } else {
                    repository.subscribe(centroId)
                    _isSubscribed.value = true
                }
            } catch (_: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
}
