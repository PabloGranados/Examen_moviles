package com.ipn.escom.locationtracker.data.repository

import androidx.lifecycle.LiveData
import com.ipn.escom.locationtracker.data.dao.LocationDao
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio para gestión de ubicaciones
 * Capa de abstracción entre ViewModel y DAO
 */
class LocationRepository(private val locationDao: LocationDao) {
    
    /**
     * Todas las ubicaciones como LiveData (ordenadas descendente)
     */
    val allLocations: LiveData<List<LocationRecord>> = locationDao.getAllLocations()
    
    /**
     * Todas las ubicaciones como Flow
     */
    val allLocationsFlow: Flow<List<LocationRecord>> = locationDao.getAllLocationsFlow()
    
    /**
     * Última ubicación como LiveData
     */
    val lastLocation: LiveData<LocationRecord?> = locationDao.getLastLocationLive()
    
    /**
     * Conteo de ubicaciones como LiveData
     */
    val locationCount: LiveData<Int> = locationDao.getLocationCountLive()
    
    /**
     * Todas las ubicaciones ordenadas ascendente (para ruta)
     */
    val allLocationsAscending: LiveData<List<LocationRecord>> = locationDao.getAllLocationsAscending()
    
    /**
     * Inserta una nueva ubicación
     */
    suspend fun insertLocation(location: LocationRecord): Long {
        return locationDao.insertLocation(location)
    }
    
    /**
     * Inserta múltiples ubicaciones
     */
    suspend fun insertLocations(locations: List<LocationRecord>) {
        locationDao.insertLocations(locations)
    }
    
    /**
     * Obtiene todas las ubicaciones como lista (ascendente)
     */
    suspend fun getAllLocationsListAsc(): List<LocationRecord> {
        return locationDao.getAllLocationsListAsc()
    }
    
    /**
     * Obtiene la última ubicación
     */
    suspend fun getLastLocation(): LocationRecord? {
        return locationDao.getLastLocation()
    }
    
    /**
     * Obtiene ubicaciones en un rango de tiempo
     */
    suspend fun getLocationsBetween(startTime: Long, endTime: Long): List<LocationRecord> {
        return locationDao.getLocationsBetween(startTime, endTime)
    }
    
    /**
     * Obtiene el conteo de ubicaciones
     */
    suspend fun getLocationCount(): Int {
        return locationDao.getLocationCount()
    }
    
    /**
     * Elimina una ubicación
     */
    suspend fun deleteLocation(location: LocationRecord) {
        locationDao.deleteLocation(location)
    }
    
    /**
     * Elimina todas las ubicaciones
     */
    suspend fun deleteAllLocations() {
        locationDao.deleteAllLocations()
    }
    
    /**
     * Elimina ubicaciones anteriores a una fecha
     */
    suspend fun deleteOlderThan(timestamp: Long) {
        locationDao.deleteOlderThan(timestamp)
    }
    
    /**
     * Obtiene las últimas N ubicaciones
     */
    suspend fun getLastNLocations(limit: Int): List<LocationRecord> {
        return locationDao.getLastNLocations(limit)
    }
}
