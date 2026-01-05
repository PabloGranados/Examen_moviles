package com.ipn.escom.locationtracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Entidad que representa un registro de ubicación
 * Almacena: latitud, longitud, timestamp y precisión
 */
@Entity(tableName = "location_records")
data class LocationRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val latitude: Double,
    
    val longitude: Double,
    
    val timestamp: Long = System.currentTimeMillis(),
    
    val accuracy: Float,
    
    val altitude: Double = 0.0,
    
    val speed: Float = 0f,
    
    val provider: String = "gps"
) {
    /**
     * Obtiene la fecha formateada del registro
     */
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * Obtiene la hora formateada del registro
     */
    fun getFormattedTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * Obtiene fecha y hora formateadas
     */
    fun getFormattedDateTime(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * Obtiene las coordenadas formateadas
     */
    fun getFormattedCoordinates(): String {
        return String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
    }
    
    /**
     * Obtiene la precisión formateada
     */
    fun getFormattedAccuracy(): String {
        return String.format(Locale.US, "±%.1f m", accuracy)
    }
}
