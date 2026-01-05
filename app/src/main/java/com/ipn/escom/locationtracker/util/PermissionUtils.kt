package com.ipn.escom.locationtracker.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Utilidades para manejo de permisos de ubicación
 */
object PermissionUtils {
    
    /**
     * Permisos básicos de ubicación
     */
    val LOCATION_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    
    /**
     * Permiso de ubicación en segundo plano (Android 10+)
     */
    val BACKGROUND_LOCATION_PERMISSION = Manifest.permission.ACCESS_BACKGROUND_LOCATION
    
    /**
     * Permiso de notificaciones (Android 13+)
     */
    val NOTIFICATION_PERMISSION = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.POST_NOTIFICATIONS
    } else null
    
    /**
     * Verifica si los permisos básicos de ubicación están concedidos
     */
    fun hasLocationPermission(context: Context): Boolean {
        return LOCATION_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * Verifica si el permiso de ubicación en segundo plano está concedido
     */
    fun hasBackgroundLocationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                BACKGROUND_LOCATION_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // No se requiere en versiones anteriores
        }
    }
    
    /**
     * Verifica si el permiso de notificaciones está concedido
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // No se requiere en versiones anteriores
        }
    }
    
    /**
     * Verifica si todos los permisos necesarios están concedidos
     */
    fun hasAllPermissions(context: Context): Boolean {
        return hasLocationPermission(context) && 
               hasBackgroundLocationPermission(context) &&
               hasNotificationPermission(context)
    }
    
    /**
     * Obtiene los permisos que faltan por conceder
     */
    fun getMissingPermissions(context: Context): List<String> {
        val missing = mutableListOf<String>()
        
        LOCATION_PERMISSIONS.forEach { permission ->
            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission)
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(context, BACKGROUND_LOCATION_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                missing.add(BACKGROUND_LOCATION_PERMISSION)
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                missing.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        return missing
    }
    
    /**
     * Verifica si se necesita mostrar explicación para algún permiso
     */
    fun shouldShowRationale(context: Context, permission: String): Boolean {
        return if (context is androidx.activity.ComponentActivity) {
            context.shouldShowRequestPermissionRationale(permission)
        } else {
            false
        }
    }
}
