package com.comunidad.mobile.presentation.ui.taskdetail.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.databinding.ItemEvidenceBinding
import com.example.comunidadfrontmobile.domain.model.Evidence
import java.text.SimpleDateFormat
import java.util.*

class EvidencesAdapter : ListAdapter<Evidence, EvidencesAdapter.EvidenceViewHolder>(EvidenceDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EvidenceViewHolder {
        val binding = ItemEvidenceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EvidenceViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: EvidenceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class EvidenceViewHolder(
        private val binding: ItemEvidenceBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(evidence: Evidence) {
            binding.apply {
                // Mostrar el tipo de evidencia
                tvTitle.text = "${evidence.category}: ${evidence.type}"
                
                // Formatear timestamp
                tvCreatedAt.text = formatDateTime(evidence.createdAt)
                
                // Mostrar quien subió la evidencia
                tvUploadedBy.text = "Por: ${evidence.uploadedBy?.name ?: "Desconocido"}"
                
                // Mostrar descripción si existe
                if (!evidence.description.isNullOrBlank()) {
                    tvDescription.visibility = View.VISIBLE
                    tvDescription.text = evidence.description
                } else {
                    tvDescription.visibility = View.GONE
                }
                
                // Mostrar monto si es voucher
                if (evidence.category == "VOUCHER" && !evidence.amount.isNullOrBlank()) {
                    tvAmount.visibility = View.VISIBLE
                    tvAmount.text = "Monto: S/. ${evidence.amount}"
                } else {
                    tvAmount.visibility = View.GONE
                }
            }
        }
        
        private fun formatDateTime(createdAt: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val date = inputFormat.parse(createdAt)
                date?.let { outputFormat.format(it) } ?: createdAt
            } catch (e: Exception) {
                createdAt
            }
        }
    }
    
    private class EvidenceDiffCallback : DiffUtil.ItemCallback<Evidence>() {
        override fun areItemsTheSame(oldItem: Evidence, newItem: Evidence): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Evidence, newItem: Evidence): Boolean {
            return oldItem == newItem
        }
    }
}
