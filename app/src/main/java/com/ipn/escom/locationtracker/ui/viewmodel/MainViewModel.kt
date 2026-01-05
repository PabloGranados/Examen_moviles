package com.ipn.escom.locationtracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.data.repository.LocationRepository
import com.ipn.escom.locationtracker.service.LocationTrackingService
import kotlinx.coroutines.launch

/**
 * ViewModel para MainActivity
 * Gestiona datos de ubicación y estado del rastreo
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: LocationRepository = 
        (application as LocationTrackerApp).repository
    
    // Ubicaciones para el historial y la ruta
    val allLocations: LiveData<List<LocationRecord>> = repository.allLocations
    val allLocationsAscending: LiveData<List<LocationRecord>> = repository.allLocationsAscending
    
    // Última ubicación
    val lastLocation: LiveData<LocationRecord?> = repository.lastLocation
    
    // Conteo de ubicaciones
    val locationCount: LiveData<Int> = repository.locationCount
    
    // Estado del rastreo desde el servicio
    val isTracking: LiveData<Boolean> = LocationTrackingService.isTracking
    
    // Ubicación actual desde el servicio
    val currentServiceLocation = LocationTrackingService.currentLocation
    
    // Errores del servicio
    val serviceError = LocationTrackingService.lastError
    
    // Estado de UI
    private val _uiState = MutableLiveData<UiState>(UiState.Idle)
    val uiState: LiveData<UiState> = _uiState
    
    /**
     * Elimina todo el historial de ubicaciones
     */
    fun clearHistory() {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading
                repository.deleteAllLocations()
                _uiState.value = UiState.Success("Historial eliminado")
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error al eliminar historial: ${e.message}")
            }
        }
    }
    
    /**
     * Obtiene ubicaciones como lista para dibujar ruta
     */
    suspend fun getLocationsForRoute(): List<LocationRecord> {
        return repository.getAllLocationsListAsc()
    }
    
    /**
     * Elimina registros anteriores a cierta fecha
     */
    fun deleteOlderThan(days: Int) {
        viewModelScope.launch {
            try {
                val timestamp = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
                repository.deleteOlderThan(timestamp)
                _uiState.value = UiState.Success("Registros antiguos eliminados")
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error: ${e.message}")
            }
        }
    }
    
    /**
     * Resetea el estado de UI
     */
    fun resetUiState() {
        _uiState.value = UiState.Idle
    }
    
    /**
     * Estados de UI
     */
    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        data class Success(val message: String) : UiState()
        data class Error(val message: String) : UiState()
    }
}
