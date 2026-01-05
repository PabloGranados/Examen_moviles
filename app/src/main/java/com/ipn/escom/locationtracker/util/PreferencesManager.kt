package com.ipn.escom.locationtracker.util

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

/**
 * Gestor de preferencias de la aplicación
 * Maneja configuración de intervalos, temas y notificaciones
 */
class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
    
    companion object {
        // Claves de preferencias
        const val KEY_UPDATE_INTERVAL = "update_interval"
        const val KEY_THEME = "app_theme"
        const val KEY_SHOW_NOTIFICATION = "show_notification"
        const val KEY_TRACKING_ACTIVE = "tracking_active"
        
        // Valores de intervalo en milisegundos
        const val INTERVAL_10_SECONDS = 10_000L
        const val INTERVAL_60_SECONDS = 60_000L
        const val INTERVAL_5_MINUTES = 300_000L
        
        // Valores de tema
        const val THEME_GUINDA = "guinda"
        const val THEME_AZUL = "azul"
        
        // Valores por defecto
        const val DEFAULT_INTERVAL = INTERVAL_60_SECONDS
        const val DEFAULT_THEME = THEME_GUINDA
        const val DEFAULT_SHOW_NOTIFICATION = true
    }
    
    /**
     * Obtiene el intervalo de actualización configurado
     */
    var updateInterval: Long
        get() = prefs.getLong(KEY_UPDATE_INTERVAL, DEFAULT_INTERVAL)
        set(value) = prefs.edit().putLong(KEY_UPDATE_INTERVAL, value).apply()
    
    /**
     * Obtiene el tema configurado
     */
    var theme: String
        get() = prefs.getString(KEY_THEME, DEFAULT_THEME) ?: DEFAULT_THEME
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()
    
    /**
     * Obtiene si se debe mostrar la notificación
     */
    var showNotification: Boolean
        get() = prefs.getBoolean(KEY_SHOW_NOTIFICATION, DEFAULT_SHOW_NOTIFICATION)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_NOTIFICATION, value).apply()
    
    /**
     * Obtiene si el rastreo está activo
     */
    var isTrackingActive: Boolean
        get() = prefs.getBoolean(KEY_TRACKING_ACTIVE, false)
        set(value) = prefs.edit().putBoolean(KEY_TRACKING_ACTIVE, value).apply()
    
    /**
     * Obtiene el nombre legible del intervalo actual
     */
    fun getIntervalName(): String {
        return when (updateInterval) {
            INTERVAL_10_SECONDS -> "10 segundos"
            INTERVAL_60_SECONDS -> "60 segundos"
            INTERVAL_5_MINUTES -> "5 minutos"
            else -> "Desconocido"
        }
    }
    
    /**
     * Obtiene el índice del intervalo para el Spinner
     */
    fun getIntervalIndex(): Int {
        return when (updateInterval) {
            INTERVAL_10_SECONDS -> 0
            INTERVAL_60_SECONDS -> 1
            INTERVAL_5_MINUTES -> 2
            else -> 1
        }
    }
    
    /**
     * Establece el intervalo por índice del Spinner
     */
    fun setIntervalByIndex(index: Int) {
        updateInterval = when (index) {
            0 -> INTERVAL_10_SECONDS
            1 -> INTERVAL_60_SECONDS
            2 -> INTERVAL_5_MINUTES
            else -> DEFAULT_INTERVAL
        }
    }
    
    /**
     * Verifica si el tema es Guinda
     */
    fun isGuindaTheme(): Boolean = theme == THEME_GUINDA
    
    /**
     * Verifica si el tema es Azul
     */
    fun isAzulTheme(): Boolean = theme == THEME_AZUL
    
    /**
     * Registra un listener para cambios en preferencias
     */
    fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener
    ) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }
    
    /**
     * Desregistra el listener de cambios
     */
    fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener
    ) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }
}
