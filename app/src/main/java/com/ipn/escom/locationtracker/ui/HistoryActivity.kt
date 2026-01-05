package com.ipn.escom.locationtracker.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ipn.escom.locationtracker.LocationTrackerApp
import com.ipn.escom.locationtracker.R
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.databinding.ActivityHistoryBinding
import com.ipn.escom.locationtracker.ui.adapter.LocationHistoryAdapter
import com.ipn.escom.locationtracker.ui.viewmodel.HistoryViewModel
import com.ipn.escom.locationtracker.util.PreferencesManager

/**
 * Activity para mostrar el historial de ubicaciones
 */
class HistoryActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: HistoryViewModel by viewModels()
    
    private lateinit var adapter: LocationHistoryAdapter
    private lateinit var app: LocationTrackerApp
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplicar tema
        app = application as LocationTrackerApp
        applyTheme()
        
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupObservers()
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
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_delete_all -> {
                    showDeleteAllDialog()
                    true
                }
                else -> false
            }
        }
    }
    
    /**
     * Configura el RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = LocationHistoryAdapter { location ->
            showDeleteLocationDialog(location)
        }
        
        binding.recyclerViewHistory.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = this@HistoryActivity.adapter
            setHasFixedSize(true)
        }
    }
    
    /**
     * Configura los observers
     */
    private fun setupObservers() {
        // Observar lista de ubicaciones
        viewModel.allLocations.observe(this) { locations ->
            adapter.submitList(locations)
            updateEmptyState(locations.isEmpty())
        }
        
        // Observar conteo
        viewModel.locationCount.observe(this) { count ->
            binding.tvCount.text = getString(R.string.history_count, count)
            binding.cardCount.visibility = if (count > 0) View.VISIBLE else View.GONE
        }
        
        // Observar estado de operaciones
        viewModel.operationState.observe(this) { state ->
            when (state) {
                is HistoryViewModel.OperationState.Loading -> {
                    binding.progressIndicator.visibility = View.VISIBLE
                }
                is HistoryViewModel.OperationState.Success -> {
                    binding.progressIndicator.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetState()
                }
                is HistoryViewModel.OperationState.Error -> {
                    binding.progressIndicator.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetState()
                }
                HistoryViewModel.OperationState.Idle -> {
                    binding.progressIndicator.visibility = View.GONE
                }
            }
        }
    }
    
    /**
     * Actualiza la visibilidad de la vista vacía
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    /**
     * Muestra diálogo para eliminar una ubicación
     */
    private fun showDeleteLocationDialog(location: LocationRecord) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_single_title)
            .setMessage(R.string.delete_single_message)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                viewModel.deleteLocation(location)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
    
    /**
     * Muestra diálogo para eliminar todo el historial
     */
    private fun showDeleteAllDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_all_title)
            .setMessage(R.string.delete_all_message)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                viewModel.clearAllHistory()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}
