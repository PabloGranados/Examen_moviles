package com.ipn.escom.locationtracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos de ubicaciones
 */
@Dao
interface LocationDao {
    
    /**
     * Inserta un nuevo registro de ubicación
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationRecord): Long
    
    /**
     * Inserta múltiples registros de ubicación
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocations(locations: List<LocationRecord>)
    
    /**
     * Obtiene todas las ubicaciones ordenadas por timestamp descendente
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp DESC")
    fun getAllLocations(): LiveData<List<LocationRecord>>
    
    /**
     * Obtiene todas las ubicaciones como Flow
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp DESC")
    fun getAllLocationsFlow(): Flow<List<LocationRecord>>
    
    /**
     * Obtiene las ubicaciones ordenadas por timestamp ascendente (para dibujar ruta)
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp ASC")
    fun getAllLocationsAscending(): LiveData<List<LocationRecord>>
    
    /**
     * Obtiene las ubicaciones como lista (para dibujar ruta)
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp ASC")
    suspend fun getAllLocationsListAsc(): List<LocationRecord>
    
    /**
     * Obtiene la última ubicación registrada
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastLocation(): LocationRecord?
    
    /**
     * Obtiene la última ubicación como LiveData
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp DESC LIMIT 1")
    fun getLastLocationLive(): LiveData<LocationRecord?>
    
    /**
     * Obtiene ubicaciones dentro de un rango de tiempo
     */
    @Query("SELECT * FROM location_records WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp ASC")
    suspend fun getLocationsBetween(startTime: Long, endTime: Long): List<LocationRecord>
    
    /**
     * Obtiene el número total de registros
     */
    @Query("SELECT COUNT(*) FROM location_records")
    suspend fun getLocationCount(): Int
    
    /**
     * Obtiene el número total de registros como LiveData
     */
    @Query("SELECT COUNT(*) FROM location_records")
    fun getLocationCountLive(): LiveData<Int>
    
    /**
     * Elimina un registro específico
     */
    @Delete
    suspend fun deleteLocation(location: LocationRecord)
    
    /**
     * Elimina todos los registros
     */
    @Query("DELETE FROM location_records")
    suspend fun deleteAllLocations()
    
    /**
     * Elimina registros anteriores a una fecha
     */
    @Query("DELETE FROM location_records WHERE timestamp < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)
    
    /**
     * Obtiene las últimas N ubicaciones
     */
    @Query("SELECT * FROM location_records ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getLastNLocations(limit: Int): List<LocationRecord>
}
