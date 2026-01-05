package com.ipn.escom.locationtracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.data.repository.LocationRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para HistoryActivity
 * Gestiona la lista de ubicaciones históricas
 */
class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: LocationRepository = 
        (application as LocationTrackerApp).repository
    
    // Todas las ubicaciones ordenadas por fecha descendente
    val allLocations: LiveData<List<LocationRecord>> = repository.allLocations
    
    // Conteo de ubicaciones
    val locationCount: LiveData<Int> = repository.locationCount
    
    // Estado de operaciones
    private val _operationState = MutableLiveData<OperationState>(OperationState.Idle)
    val operationState: LiveData<OperationState> = _operationState
    
    /**
     * Elimina una ubicación específica
     */
    fun deleteLocation(location: LocationRecord) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.deleteLocation(location)
                _operationState.value = OperationState.Success("Ubicación eliminada")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error("Error al eliminar: ${e.message}")
            }
        }
    }
    
    /**
     * Elimina todo el historial
     */
    fun clearAllHistory() {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.deleteAllLocations()
                _operationState.value = OperationState.Success("Historial eliminado completamente")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error("Error al eliminar historial: ${e.message}")
            }
        }
    }
    
    /**
     * Elimina ubicaciones más antiguas que X días
     */
    fun deleteOlderThan(days: Int) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                val timestamp = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
                repository.deleteOlderThan(timestamp)
                _operationState.value = OperationState.Success("Registros antiguos eliminados")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error("Error: ${e.message}")
            }
        }
    }
    
    /**
     * Resetea el estado
     */
    fun resetState() {
        _operationState.value = OperationState.Idle
    }
    
    /**
     * Estados de operación
     */
    sealed class OperationState {
        object Idle : OperationState()
        object Loading : OperationState()
        data class Success(val message: String) : OperationState()
        data class Error(val message: String) : OperationState()
    }
}
