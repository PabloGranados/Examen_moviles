package com.ipn.escom.locationtracker.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.R
import com.ipn.escom.locationtracker.databinding.ActivitySettingsBinding
import com.ipn.escom.locationtracker.service.LocationTrackingService
import com.ipn.escom.locationtracker.util.PreferencesManager
import kotlinx.coroutines.launch

/**
 * Activity de configuración
 */
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var app: LocationTrackerApp
    
    private var themeChanged = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplicar tema
        app = application as LocationTrackerApp
        applyTheme()
        
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupUI()
    }
    
    /**
     * Aplica el tema configurado
     */
    private fun applyTheme() {
        when (app.preferencesManager.theme) {
            PreferencesManager.THEME_GUINDA -> setTheme(R.style.Theme_LocationTracker_Guinda)
            PreferencesManager.THEME_AZUL -> setTheme(R.style.Theme_LocationTracker_Azul)
        }
    }
    
    /**
     * Configura la toolbar
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            handleBackPress()
        }
    }
    
    /**
     * Configura la UI
     */
    private fun setupUI() {
        // Configurar RadioGroup de tema
        when (app.preferencesManager.theme) {
            PreferencesManager.THEME_GUINDA -> binding.radioGuinda.isChecked = true
            PreferencesManager.THEME_AZUL -> binding.radioAzul.isChecked = true
        }
        
        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            val newTheme = when (checkedId) {
                R.id.radioGuinda -> PreferencesManager.THEME_GUINDA
                R.id.radioAzul -> PreferencesManager.THEME_AZUL
                else -> PreferencesManager.THEME_GUINDA
            }
            
            if (newTheme != app.preferencesManager.theme) {
                app.preferencesManager.theme = newTheme
                themeChanged = true
                Toast.makeText(this, R.string.msg_theme_changed, Toast.LENGTH_SHORT).show()
            }
        }
        
        // Configurar spinner de intervalo
        binding.spinnerInterval.setSelection(app.preferencesManager.getIntervalIndex())
        binding.spinnerInterval.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                app.preferencesManager.setIntervalByIndex(position)
                
                // Si el rastreo está activo, actualizar intervalo
                if (LocationTrackingService.isTracking.value == true) {
                    val intent = Intent(this@SettingsActivity, LocationTrackingService::class.java).apply {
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
        
        // Botón limpiar historial
        binding.btnClearHistory.setOnClickListener {
            showClearHistoryDialog()
        }
    }
    
    /**
     * Muestra diálogo para limpiar historial
     */
    private fun showClearHistoryDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_all_title)
            .setMessage(R.string.delete_all_message)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                lifecycleScope.launch {
                    app.repository.deleteAllLocations()
                    Toast.makeText(
                        this@SettingsActivity,
                        R.string.msg_history_cleared,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
    
    /**
     * Maneja el botón de retroceso
     */
    private fun handleBackPress() {
        if (themeChanged) {
            // Reiniciar la app para aplicar el nuevo tema
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        } else {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        handleBackPress()
    }
}
