package com.comunidad.mobile.presentation.ui.evidencelist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.comunidad.mobile.databinding.ItemEvidenceBinding
import com.example.comunidadfrontmobile.domain.model.Evidence
import java.text.SimpleDateFormat
import java.util.*

class EvidenceAdapter(
    private val category: String,
    private val onItemClick: (Evidence) -> Unit
) : ListAdapter<Evidence, EvidenceAdapter.EvidenceViewHolder>(EvidenceDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EvidenceViewHolder {
        val binding = ItemEvidenceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EvidenceViewHolder(binding, category, onItemClick)
    }
    
    override fun onBindViewHolder(holder: EvidenceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class EvidenceViewHolder(
        private val binding: ItemEvidenceBinding,
        private val category: String,
        private val onItemClick: (Evidence) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(evidence: Evidence) {
            binding.apply {
                // Click listener para abrir la evidencia
                root.setOnClickListener {
                    onItemClick(evidence)
                }
                
                // Configurar según el tipo/categoría
                when (category) {
                    "EVIDENCE" -> bindPhoto(evidence)
                    "INCIDENT" -> bindIncident(evidence)
                    "VOUCHER" -> bindVoucher(evidence)
                    "AUDIO" -> bindAudio(evidence)
                    else -> bindGeneric(evidence)
                }
                
                // Fecha
                tvCreatedAt.text = formatDate(evidence.createdAt)
                
                // Subido por
                tvUploadedBy.text = "Por: ${evidence.uploadedBy?.name ?: "Desconocido"}"
                
                // Descripción
                if (!evidence.description.isNullOrBlank()) {
                    tvDescription.visibility = View.VISIBLE
                    tvDescription.text = evidence.description
                } else {
                    tvDescription.visibility = View.GONE
                }
            }
        }
        
        private fun bindPhoto(evidence: Evidence) {
            binding.apply {
                ivThumbnail.visibility = View.VISIBLE
                tvTypeIcon.visibility = View.GONE
                tvAmount.visibility = View.GONE
                
                // Cargar imagen con Glide
                val baseUrl = "http://192.168.18.12:3000"
                val imageUrl = "$baseUrl/${evidence.filePath}"
                
                android.util.Log.d("EvidenceAdapter", "Loading image: $imageUrl")
                
                Glide.with(binding.root.context)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .centerCrop()
                    .into(ivThumbnail)
                
                tvTitle.text = "Foto de evidencia"
            }
        }
        
        private fun bindIncident(evidence: Evidence) {
            binding.apply {
                ivThumbnail.visibility = View.VISIBLE
                tvTypeIcon.visibility = View.GONE
                tvAmount.visibility = View.GONE
                
                // Para videos, cargar thumbnail o mostrar ícono
                val baseUrl = "http://192.168.18.12:3000"
                val videoUrl = "$baseUrl/${evidence.filePath}"
                
                android.util.Log.d("EvidenceAdapter", "Loading video: $videoUrl")
                
                Glide.with(binding.root.context)
                    .load(videoUrl)
                    .placeholder(android.R.drawable.ic_media_play)
                    .error(android.R.drawable.ic_media_play)
                    .centerCrop()
                    .into(ivThumbnail)
                
                tvTitle.text = "Video de incidencia"
            }
        }
        
        private fun bindVoucher(evidence: Evidence) {
            binding.apply {
                ivThumbnail.visibility = View.VISIBLE
                tvTypeIcon.visibility = View.GONE
                tvAmount.visibility = View.VISIBLE
                
                // Cargar imagen del voucher
                val baseUrl = "http://192.168.18.12:3000"
                val imageUrl = "$baseUrl/${evidence.filePath}"
                
                android.util.Log.d("EvidenceAdapter", "Loading voucher: $imageUrl")
                
                Glide.with(binding.root.context)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_close_clear_cancel)
                    .centerCrop()
                    .into(ivThumbnail)
                
                tvTitle.text = "Voucher"
                
                // Mostrar monto si existe
                val amount = evidence.amount ?: "0.00"
                tvAmount.text = "Monto: S/. $amount"
            }
        }
        
        private fun bindAudio(evidence: Evidence) {
            binding.apply {
                ivThumbnail.visibility = View.GONE
                tvTypeIcon.visibility = View.VISIBLE
                tvAmount.visibility = View.GONE
                
                tvTypeIcon.text = "🎵"
                tvTitle.text = "Audio grabado"
            }
        }
        
        private fun bindGeneric(evidence: Evidence) {
            binding.apply {
                ivThumbnail.visibility = View.GONE
                tvTypeIcon.visibility = View.VISIBLE
                tvAmount.visibility = View.GONE
                
                tvTypeIcon.text = "📄"
                tvTitle.text = "Evidencia"
            }
        }
        
        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e: Exception) {
                dateString
            }
        }
    }
    
    class EvidenceDiffCallback : DiffUtil.ItemCallback<Evidence>() {
        override fun areItemsTheSame(oldItem: Evidence, newItem: Evidence): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Evidence, newItem: Evidence): Boolean {
            return oldItem == newItem
        }
    }
}
