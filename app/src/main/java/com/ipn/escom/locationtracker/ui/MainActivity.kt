package com.ipn.escom.locationtracker.ui

import android.Manifest
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.R
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.databinding.ActivityMainBinding
import com.ipn.escom.locationtracker.service.LocationTrackingService
import com.ipn.escom.locationtracker.ui.viewmodel.MainViewModel
import com.ipn.escom.locationtracker.util.PermissionUtils
import com.ipn.escom.locationtracker.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Activity principal con mapa OpenStreetMap y controles de rastreo
 * Usa OSMDroid - GRATUITO y sin necesidad de API key
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    
    private lateinit var mapView: MapView
    private var currentMarker: Marker? = null
    private var routePolyline: Polyline? = null
    
    private lateinit var app: LocationTrackerApp
    
    // Launcher para permisos de ubicación
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        
        if (fineLocationGranted || coarseLocationGranted) {
            requestBackgroundLocationPermission()
        } else {
            showPermissionDeniedDialog()
        }
    }
    
    // Launcher para permiso de ubicación en segundo plano
    private val backgroundLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            requestNotificationPermission()
        } else {
            Toast.makeText(
                this,
                "El rastreo en segundo plano estará limitado",
                Toast.LENGTH_LONG
            ).show()
            requestNotificationPermission()
        }
    }
    
    // Launcher para permiso de notificaciones
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                this,
                "Las notificaciones están desactivadas",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplicar tema antes de super.onCreate
        app = application as LocationTrackerApp
        applyTheme()
        
        super.onCreate(savedInstanceState)
        
        // Configurar OSMDroid ANTES de inflar el layout
        configureOSMDroid()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupMap()
        setupUI()
        setupObservers()
        
        // Solicitar permisos si no están concedidos
        if (!PermissionUtils.hasLocationPermission(this)) {
            requestLocationPermissions()
        }
    }
    
    /**
     * Configura OSMDroid - necesario antes de usar el mapa
     */
    private fun configureOSMDroid() {
        // Configuración de OSMDroid
        Configuration.getInstance().apply {
            // Cargar configuración desde SharedPreferences
            load(this@MainActivity, PreferenceManager.getDefaultSharedPreferences(this@MainActivity))
            // User agent para identificar la app (requerido por OSM)
            userAgentValue = packageName
        }
    }
    
    override fun onResume() {
        super.onResume()
        mapView.onResume()
        updateTrackingUI(LocationTrackingService.isTracking.value ?: false)
    }
    
    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
    
    /**
     * Aplica el tema configurado
     */
    private fun applyTheme() {
        val theme = app.preferencesManager.theme
        when (theme) {
            PreferencesManager.THEME_GUINDA -> setTheme(R.style.Theme_LocationTracker_Guinda)
            PreferencesManager.THEME_AZUL -> setTheme(R.style.Theme_LocationTracker_Azul)
        }
    }
    
    /**
     * Configura la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    true
                }
                R.id.action_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
    
    /**
     * Configura el mapa OpenStreetMap
     */
    private fun setupMap() {
        mapView = binding.mapView
        
        // Configurar el mapa
        mapView.apply {
            // Usar tiles de OpenStreetMap (GRATIS)
            setTileSource(TileSourceFactory.MAPNIK)
            
            // Habilitar controles
            setMultiTouchControls(true)
            
            // Configurar zoom
            controller.setZoom(15.0)
            
            // Posición inicial (Ciudad de México - ESCOM/IPN)
            controller.setCenter(GeoPoint(19.5044, -99.1467))
            
            // Configurar límites de zoom
            minZoomLevel = 4.0
            maxZoomLevel = 19.0
        }
        
        // Cargar ruta existente
        loadRoute()
        
        // Botón para centrar en ubicación actual
        binding.fabMyLocation.setOnClickListener {
            centerOnCurrentLocation()
        }
    }
    
    /**
     * Configura la UI
     */
    private fun setupUI() {
        // Configurar spinner de intervalo
        binding.spinnerInterval.setSelection(app.preferencesManager.getIntervalIndex())
        binding.spinnerInterval.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                app.preferencesManager.setIntervalByIndex(position)
                
                // Si el rastreo está activo, actualizar el intervalo
                if (LocationTrackingService.isTracking.value == true) {
                    val intent = Intent(this@MainActivity, LocationTrackingService::class.java).apply {
                        action = LocationTrackingService.ACTION_UPDATE_INTERVAL
                    }
                    startService(intent)
                }
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        // Switch de notificación
        binding.switchNotification.isChecked = app.preferencesManager.showNotification
        binding.switchNotification.setOnCheckedChangeListener { _, isChecked ->
            app.preferencesManager.showNotification = isChecked
        }
        
        // Botón de inicio/detener rastreo
        binding.btnToggleTracking.setOnClickListener {
            toggleTracking()
        }
        
        // Botón de historial
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        
        // Botón de limpiar historial
        binding.btnClearHistory.setOnClickListener {
            showClearHistoryDialog()
        }
    }
    
    /**
     * Configura los observers de LiveData
     */
    private fun setupObservers() {
        // Observar estado del rastreo
        viewModel.isTracking.observe(this) { isTracking ->
            updateTrackingUI(isTracking)
        }
        
        // Observar ubicación actual del servicio
        viewModel.currentServiceLocation.observe(this) { location ->
            location?.let { updateLocationUI(it) }
        }
        
        // Observar errores del servicio
        viewModel.serviceError.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
        
        // Observar ubicaciones para la ruta
        viewModel.allLocationsAscending.observe(this) { locations ->
            updateRoute(locations)
        }
        
        // Observar conteo de ubicaciones
        viewModel.locationCount.observe(this) { count ->
            binding.tvLocationCount.text = getString(R.string.history_count, count)
        }
        
        // Observar estado de UI
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is MainViewModel.UiState.Loading -> { }
                is MainViewModel.UiState.Success -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetUiState()
                }
                is MainViewModel.UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetUiState()
                }
                MainViewModel.UiState.Idle -> {}
            }
        }
    }
    
    /**
     * Inicia o detiene el rastreo
     */
    private fun toggleTracking() {
        if (!PermissionUtils.hasLocationPermission(this)) {
            requestLocationPermissions()
            return
        }
        
        val isTracking = LocationTrackingService.isTracking.value ?: false
        
        val intent = Intent(this, LocationTrackingService::class.java).apply {
            action = if (isTracking) {
                LocationTrackingService.ACTION_STOP_TRACKING
            } else {
                LocationTrackingService.ACTION_START_TRACKING
            }
        }
        
        if (isTracking) {
            stopService(intent)
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
    }
    
    /**
     * Actualiza la UI según el estado del rastreo
     */
    private fun updateTrackingUI(isTracking: Boolean) {
        if (isTracking) {
            binding.statusIndicator.setBackgroundResource(R.drawable.status_indicator_active)
            binding.tvTrackingStatus.text = getString(R.string.tracking_status_active)
            binding.btnToggleTracking.text = getString(R.string.btn_stop_tracking)
            binding.btnToggleTracking.setIconResource(R.drawable.ic_stop)
        } else {
            binding.statusIndicator.setBackgroundResource(R.drawable.status_indicator_inactive)
            binding.tvTrackingStatus.text = getString(R.string.tracking_status_inactive)
            binding.btnToggleTracking.text = getString(R.string.btn_start_tracking)
            binding.btnToggleTracking.setIconResource(R.drawable.ic_play)
        }
    }
    
    /**
     * Actualiza la UI con una nueva ubicación
     */
    private fun updateLocationUI(location: Location) {
        // Actualizar coordenadas
        binding.tvCoordinates.text = String.format(
            "%.6f, %.6f",
            location.latitude,
            location.longitude
        )
        
        // Actualizar precisión
        binding.tvAccuracy.text = String.format("±%.1f m", location.accuracy)
        
        // Actualizar mapa
        updateMapLocation(location)
    }
    
    /**
     * Actualiza la posición en el mapa OpenStreetMap
     */
    private fun updateMapLocation(location: Location) {
        val geoPoint = GeoPoint(location.latitude, location.longitude)
        
        // Mover o crear marcador
        if (currentMarker == null) {
            currentMarker = Marker(mapView).apply {
                position = geoPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "Tu ubicación"
                snippet = "Precisión: ±${location.accuracy.toInt()}m"
            }
            mapView.overlays.add(currentMarker)
            
            // Centrar el mapa en la primera ubicación
            mapView.controller.animateTo(geoPoint, 17.0, 1000)
        } else {
            currentMarker?.position = geoPoint
            currentMarker?.snippet = "Precisión: ±${location.accuracy.toInt()}m"
        }
        
        mapView.invalidate()
    }
    
    /**
     * Centra el mapa en la ubicación actual
     */
    private fun centerOnCurrentLocation() {
        val location = LocationTrackingService.currentLocation.value
        if (location != null) {
            val geoPoint = GeoPoint(location.latitude, location.longitude)
            mapView.controller.animateTo(geoPoint, 17.0, 1000)
        } else {
            Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * Carga la ruta existente
     */
    private fun loadRoute() {
        CoroutineScope(Dispatchers.Main).launch {
            val locations = withContext(Dispatchers.IO) {
                viewModel.getLocationsForRoute()
            }
            updateRoute(locations)
        }
    }
    
    /**
     * Actualiza la ruta en el mapa OpenStreetMap
     */
    private fun updateRoute(locations: List<LocationRecord>) {
        // Eliminar ruta anterior
        routePolyline?.let { mapView.overlays.remove(it) }
        
        if (locations.size < 2) return
        
        // Crear lista de puntos
        val points = locations.map { GeoPoint(it.latitude, it.longitude) }
        
        // Crear polyline para la ruta
        routePolyline = Polyline().apply {
            setPoints(points)
            outlinePaint.color = ContextCompat.getColor(this@MainActivity, R.color.route_color)
            outlinePaint.strokeWidth = 8f
        }
        
        // Añadir al mapa (antes del marcador para que quede debajo)
        val markerIndex = mapView.overlays.indexOf(currentMarker)
        if (markerIndex >= 0) {
            mapView.overlays.add(markerIndex, routePolyline)
        } else {
            mapView.overlays.add(routePolyline)
        }
        
        // Si hay ubicaciones y no hay marcador, centrar en la última
        if (currentMarker == null && points.isNotEmpty()) {
            mapView.controller.setCenter(points.last())
        }
        
        mapView.invalidate()
    }
    
    /**
     * Muestra diálogo para limpiar historial
     */
    private fun showClearHistoryDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_all_title)
            .setMessage(R.string.delete_all_message)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                viewModel.clearHistory()
                routePolyline?.let { mapView.overlays.remove(it) }
                routePolyline = null
                mapView.invalidate()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
    
    // ==================== Permisos ====================
    
    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(PermissionUtils.LOCATION_PERMISSIONS)
    }
    
    private fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!PermissionUtils.hasBackgroundLocationPermission(this)) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.permission_required_title)
                    .setMessage(R.string.permission_background_rationale)
                    .setPositiveButton(R.string.btn_ok) { _, _ ->
                        backgroundLocationPermissionLauncher.launch(
                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                        )
                    }
                    .setNegativeButton(R.string.btn_cancel) { _, _ ->
                        requestNotificationPermission()
                    }
                    .show()
            } else {
                requestNotificationPermission()
            }
        } else {
            requestNotificationPermission()
        }
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!PermissionUtils.hasNotificationPermission(this)) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    
    private fun showPermissionDeniedDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_required_title)
            .setMessage(R.string.permission_location_rationale)
            .setPositiveButton(R.string.permission_go_to_settings) { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}
