package com.ipn.escom.locationtracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ipn.escom.locationtracker.data.entity.LocationRecord
import com.ipn.escom.locationtracker.databinding.ItemLocationHistoryBinding

/**
 * Adapter para la lista de historial de ubicaciones
 */
class LocationHistoryAdapter(
    private val onItemClick: (LocationRecord) -> Unit
) : ListAdapter<LocationRecord, LocationHistoryAdapter.LocationViewHolder>(LocationDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LocationViewHolder(binding, onItemClick)
    }
    
    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        holder.bind(getItem(position), itemCount - position)
    }
    
    class LocationViewHolder(
        private val binding: ItemLocationHistoryBinding,
        private val onItemClick: (LocationRecord) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(location: LocationRecord, index: Int) {
            binding.apply {
                // Coordenadas
                tvCoordinates.text = location.getFormattedCoordinates()
                
                // Fecha y hora
                tvDateTime.text = location.getFormattedDateTime()
                
                // Precisión
                tvAccuracy.text = "Precisión: ${location.getFormattedAccuracy()}"
                
                // Índice
                tvIndex.text = "#$index"
                
                // Click listener para eliminar
                root.setOnLongClickListener {
                    onItemClick(location)
                    true
                }
            }
        }
    }
    
    /**
     * DiffCallback para comparar elementos
     */
    class LocationDiffCallback : DiffUtil.ItemCallback<LocationRecord>() {
        override fun areItemsTheSame(oldItem: LocationRecord, newItem: LocationRecord): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: LocationRecord, newItem: LocationRecord): Boolean {
            return oldItem == newItem
        }
    }
}
