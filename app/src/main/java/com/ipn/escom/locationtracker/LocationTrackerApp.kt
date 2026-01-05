package com.ipn.escom.locationtracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.ipn.escom.locationtracker.data.database.LocationDatabase
import com.ipn.escom.locationtracker.data.repository.LocationRepository
import com.ipn.escom.locationtracker.util.PreferencesManager

/**
 * Clase Application principal
 * Inicializa componentes globales de la aplicación
 */
class LocationTrackerApp : Application() {
    
    // Base de datos lazy initialization
    val database: LocationDatabase by lazy {
        LocationDatabase.getDatabase(this)
    }
    
    // Repositorio lazy initialization
    val repository: LocationRepository by lazy {
        LocationRepository(database.locationDao())
    }
    
    // Gestor de preferencias
    lateinit var preferencesManager: PreferencesManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Inicializar preferencias
        preferencesManager = PreferencesManager(this)
        
        // Crear canal de notificación
        createNotificationChannel()
    }
    
    /**
     * Crea el canal de notificación para el servicio de ubicación
     * Requerido para Android 8.0 (API 26) y superior
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Rastreo de Ubicación",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificación del servicio de rastreo de ubicación"
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    companion object {
        const val NOTIFICATION_CHANNEL_ID = "location_tracking_channel"
        const val NOTIFICATION_ID = 1001
        
        @Volatile
        private var instance: LocationTrackerApp? = null
        
        fun getInstance(): LocationTrackerApp {
            return instance ?: throw IllegalStateException(
                "LocationTrackerApp no ha sido inicializada"
            )
        }
    }
}
