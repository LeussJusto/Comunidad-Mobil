package com.comunidad.mobile.presentation.ui.taskdetail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.databinding.ItemIncidentBinding
import com.comunidad.mobile.presentation.ui.taskdetail.IncidentItem

class IncidentsAdapter : ListAdapter<IncidentItem, IncidentsAdapter.IncidentViewHolder>(IncidentDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidentViewHolder {
        val binding = ItemIncidentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IncidentViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: IncidentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class IncidentViewHolder(
        private val binding: ItemIncidentBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(incident: IncidentItem) {
            binding.apply {
                tvIncidentTitle.text = incident.title
                tvIncidentTime.text = incident.timestamp
            }
        }
    }
    
    private class IncidentDiffCallback : DiffUtil.ItemCallback<IncidentItem>() {
        override fun areItemsTheSame(oldItem: IncidentItem, newItem: IncidentItem): Boolean {
            return oldItem.title == newItem.title
        }
        
        override fun areContentsTheSame(oldItem: IncidentItem, newItem: IncidentItem): Boolean {
            return oldItem == newItem
        }
    }
}
