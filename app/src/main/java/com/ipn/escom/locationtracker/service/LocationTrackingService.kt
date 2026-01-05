package com.ipn.escom.locationtracker.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.location.*
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.R
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.ui.MainActivity
import kotlinx.coroutines.*

/**
 * Servicio en Foreground para rastreo de ubicación en segundo plano
 * Continúa funcionando incluso cuando la app está minimizada
 */
class LocationTrackingService : Service() {
    
    companion object {
        private const val TAG = "LocationTrackingService"
        
        // Acciones del servicio
        const val ACTION_START_TRACKING = "com.ipn.escom.locationtracker.START_TRACKING"
        const val ACTION_STOP_TRACKING = "com.ipn.escom.locationtracker.STOP_TRACKING"
        const val ACTION_UPDATE_INTERVAL = "com.ipn.escom.locationtracker.UPDATE_INTERVAL"
        
        // Estados del servicio
        private val _isTracking = MutableLiveData(false)
        val isTracking: LiveData<Boolean> = _isTracking
        
        private val _currentLocation = MutableLiveData<Location?>()
        val currentLocation: LiveData<Location?> = _currentLocation
        
        private val _lastError = MutableLiveData<String?>()
        val lastError: LiveData<String?> = _lastError
    }
    
    // Binder para comunicación con Activity
    private val binder = LocalBinder()
    
    inner class LocalBinder : Binder() {
        fun getService(): LocationTrackingService = this@LocationTrackingService
    }
    
    // Cliente de ubicación de Google
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var locationRequest: LocationRequest? = null
    
    // Coroutine scope para operaciones de base de datos
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Referencia a la aplicación
    private val app: LocationTrackerApp by lazy { application as LocationTrackerApp }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Servicio creado")
        
        // Inicializar cliente de ubicación
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        // Configurar callback de ubicación
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    Log.d(TAG, "Nueva ubicación: ${location.latitude}, ${location.longitude}")
                    _currentLocation.postValue(location)
                    saveLocation(location)
                }
            }
            
            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!availability.isLocationAvailable) {
                    Log.w(TAG, "Ubicación no disponible")
                    _lastError.postValue("GPS no disponible")
                }
            }
        }
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: ${intent?.action}")
        
        when (intent?.action) {
            ACTION_START_TRACKING -> startTracking()
            ACTION_STOP_TRACKING -> stopTracking()
            ACTION_UPDATE_INTERVAL -> updateLocationRequest()
            else -> {
                // Si el servicio se reinicia, verificar si debe continuar
                if (app.preferencesManager.isTrackingActive) {
                    startTracking()
                }
            }
        }
        
        return START_STICKY
    }
    
    /**
     * Inicia el rastreo de ubicación
     */
    private fun startTracking() {
        Log.d(TAG, "Iniciando rastreo")
        
        try {
            // Crear la solicitud de ubicación
            createLocationRequest()
            
            // Iniciar servicio en foreground
            startForeground(
                LocationTrackerApp.NOTIFICATION_ID,
                createNotification()
            )
            
            // Solicitar actualizaciones de ubicación
            fusedLocationClient.requestLocationUpdates(
                locationRequest!!,
                locationCallback,
                Looper.getMainLooper()
            )
            
            _isTracking.postValue(true)
            app.preferencesManager.isTrackingActive = true
            _lastError.postValue(null)
            
            Log.d(TAG, "Rastreo iniciado exitosamente")
            
        } catch (e: SecurityException) {
            Log.e(TAG, "Error de permisos: ${e.message}")
            _lastError.postValue("Permisos de ubicación no concedidos")
            stopSelf()
        } catch (e: Exception) {
            Log.e(TAG, "Error al iniciar rastreo: ${e.message}")
            _lastError.postValue("Error al iniciar rastreo: ${e.message}")
            stopSelf()
        }
    }
    
    /**
     * Detiene el rastreo de ubicación
     */
    private fun stopTracking() {
        Log.d(TAG, "Deteniendo rastreo")
        
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            _isTracking.postValue(false)
            app.preferencesManager.isTrackingActive = false
            
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            
            Log.d(TAG, "Rastreo detenido")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al detener rastreo: ${e.message}")
        }
    }
    
    /**
     * Crea la solicitud de ubicación con el intervalo configurado
     */
    private fun createLocationRequest() {
        val interval = app.preferencesManager.updateInterval
        
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            interval
        ).apply {
            setMinUpdateIntervalMillis(interval / 2)
            setMaxUpdateDelayMillis(interval * 2)
            setWaitForAccurateLocation(false)
        }.build()
        
        Log.d(TAG, "LocationRequest creado con intervalo: $interval ms")
    }
    
    /**
     * Actualiza el intervalo de ubicación
     */
    private fun updateLocationRequest() {
        if (_isTracking.value == true) {
            try {
                fusedLocationClient.removeLocationUpdates(locationCallback)
                createLocationRequest()
                fusedLocationClient.requestLocationUpdates(
                    locationRequest!!,
                    locationCallback,
                    Looper.getMainLooper()
                )
                
                // Actualizar notificación
                val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
                notificationManager.notify(
                    LocationTrackerApp.NOTIFICATION_ID,
                    createNotification()
                )
                
                Log.d(TAG, "Intervalo de ubicación actualizado")
            } catch (e: SecurityException) {
                Log.e(TAG, "Error de permisos al actualizar: ${e.message}")
            }
        }
    }
    
    /**
     * Guarda la ubicación en la base de datos
     */
    private fun saveLocation(location: Location) {
        serviceScope.launch {
            try {
                val record = LocationRecord(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    timestamp = System.currentTimeMillis(),
                    accuracy = location.accuracy,
                    altitude = location.altitude,
                    speed = location.speed,
                    provider = location.provider ?: "gps"
                )
                
                app.repository.insertLocation(record)
                Log.d(TAG, "Ubicación guardada: ${record.getFormattedCoordinates()}")
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar ubicación: ${e.message}")
            }
        }
    }
    
    /**
     * Crea la notificación para el servicio en foreground
     */
    private fun createNotification(): Notification {
        // Intent para abrir la app al tocar la notificación
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Intent para detener el rastreo
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LocationTrackingService::class.java).apply {
                action = ACTION_STOP_TRACKING
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val intervalName = app.preferencesManager.getIntervalName()
        
        return NotificationCompat.Builder(this, LocationTrackerApp.NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Rastreo de Ubicación Activo")
            .setContentText("Actualizando cada $intervalName")
            .setSmallIcon(R.drawable.ic_location)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_stop,
                "Detener",
                stopIntent
            )
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }
    
    /**
     * Actualiza la visibilidad de la notificación
     */
    fun updateNotificationVisibility(show: Boolean) {
        if (_isTracking.value == true) {
            if (show) {
                val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
                notificationManager.notify(
                    LocationTrackerApp.NOTIFICATION_ID,
                    createNotification()
                )
            } else {
                // En Android, no podemos ocultar completamente la notificación de foreground
                // pero podemos reducir su prioridad
                val notification = NotificationCompat.Builder(this, LocationTrackerApp.NOTIFICATION_CHANNEL_ID)
                    .setContentTitle("Rastreo activo")
                    .setSmallIcon(R.drawable.ic_location)
                    .setOngoing(true)
                    .setPriority(NotificationCompat.PRIORITY_MIN)
                    .build()
                
                val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
                notificationManager.notify(LocationTrackerApp.NOTIFICATION_ID, notification)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Servicio destruido")
        
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            Log.e(TAG, "Error al limpiar: ${e.message}")
        }
        
        serviceScope.cancel()
        _isTracking.postValue(false)
    }
}
