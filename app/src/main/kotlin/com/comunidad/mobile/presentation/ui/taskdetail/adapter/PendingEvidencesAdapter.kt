package com.comunidad.mobile.presentation.ui.taskdetail.adapter

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.R
import com.comunidad.mobile.databinding.ItemPendingEvidenceBinding
import com.comunidad.mobile.presentation.ui.taskdetail.PendingEvidenceItem
import java.io.IOException

class PendingEvidencesAdapter : ListAdapter<PendingEvidenceItem, PendingEvidencesAdapter.ViewHolder>(DiffCallback()) {
    
    private var currentMediaPlayer: MediaPlayer? = null
    private var currentPlayingId: String? = null
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPendingEvidenceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, this)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        releaseMediaPlayer()
    }
    
    fun releaseMediaPlayer() {
        currentMediaPlayer?.release()
        currentMediaPlayer = null
        currentPlayingId = null
    }
    
    fun playAudio(audioPath: String, itemId: String) {
        // Si ya está reproduciendo este audio, pausar
        if (currentPlayingId == itemId && currentMediaPlayer?.isPlaying == true) {
            currentMediaPlayer?.pause()
            return
        }
        
        // Liberar reproductor anterior
        releaseMediaPlayer()
        
        try {
            currentMediaPlayer = MediaPlayer().apply {
                setDataSource(audioPath)
                prepare()
                start()
                currentPlayingId = itemId
                
                setOnCompletionListener {
                    releaseMediaPlayer()
                }
            }
        } catch (e: IOException) {
            Toast.makeText(
                currentList.firstOrNull()?.let { return@let null },
                "Error al reproducir audio",
                Toast.LENGTH_SHORT
            )
        }
    }
    
    class ViewHolder(
        private val binding: ItemPendingEvidenceBinding,
        private val adapter: PendingEvidencesAdapter
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: PendingEvidenceItem) {
            binding.apply {
                // Nombre con tipo
                tvEvidenceName.text = "${item.type}: ${item.fileName}"
                
                // Timestamp
                tvEvidenceTime.text = item.timestamp
                
                // Según el tipo
                when (item.type) {
                    "PHOTO" -> {
                        // Icono
                        ivEvidenceIcon.setImageResource(R.drawable.ic_camera)
                        ivEvidenceIcon.setColorFilter(
                            root.context.getColor(R.color.success)
                        )
                        
                        // Mostrar preview de la imagen
                        ivPhotoPreview.visibility = View.VISIBLE
                        tvAudioHint.visibility = View.GONE
                        
                        // Cargar imagen desde URI
                        item.uri?.let { uri ->
                            try {
                                ivPhotoPreview.setImageURI(uri)
                            } catch (e: Exception) {
                                ivPhotoPreview.visibility = View.GONE
                            }
                        }
                        
                        // Click para ver imagen en grande (futuro)
                        root.setOnClickListener {
                            Toast.makeText(
                                root.context,
                                "Vista previa de imagen",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    "VOUCHER" -> {
                        // Icono de documento
                        ivEvidenceIcon.setImageResource(R.drawable.ic_document)
                        ivEvidenceIcon.setColorFilter(
                            root.context.getColor(R.color.warning)
                        )
                        
                        // Mostrar preview de la imagen del voucher
                        ivPhotoPreview.visibility = View.VISIBLE
                        tvAudioHint.visibility = View.GONE
                        
                        // Cargar imagen desde URI
                        item.uri?.let { uri ->
                            try {
                                ivPhotoPreview.setImageURI(uri)
                            } catch (e: Exception) {
                                ivPhotoPreview.visibility = View.GONE
                            }
                        }
                        
                        // Click para ver voucher en grande (futuro)
                        root.setOnClickListener {
                            Toast.makeText(
                                root.context,
                                "Vista previa de voucher",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    "AUDIO" -> {
                        // Icono
                        ivEvidenceIcon.setImageResource(R.drawable.ic_mic)
                        ivEvidenceIcon.setColorFilter(
                            root.context.getColor(R.color.info)
                        )
                        
                        // Ocultar preview de imagen
                        ivPhotoPreview.visibility = View.GONE
                        tvAudioHint.visibility = View.VISIBLE
                        
                        // Click para reproducir audio
                        root.setOnClickListener {
                            item.filePath?.let { path ->
                                adapter.playAudio(path, item.id)
                                Toast.makeText(
                                    root.context,
                                    "Reproduciendo audio...",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    else -> {
                        ivEvidenceIcon.setImageResource(R.drawable.ic_document)
                        ivEvidenceIcon.setColorFilter(
                            root.context.getColor(R.color.text_secondary)
                        )
                        ivPhotoPreview.visibility = View.GONE
                        tvAudioHint.visibility = View.GONE
                    }
                }
                
                // Soporte para VIDEO
                if (item.type == "VIDEO") {
                    ivEvidenceIcon.setImageResource(R.drawable.ic_video)
                    ivEvidenceIcon.setColorFilter(
                        root.context.getColor(R.color.error)
                    )
                    
                    // Mostrar thumbnail extraído del video
                    ivPhotoPreview.visibility = View.VISIBLE
                    ivPhotoPreview.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                    tvAudioHint.visibility = View.VISIBLE
                    tvAudioHint.text = "Toca para reproducir video"
                    
                    // Extraer miniatura del video
                    item.uri?.let { uri ->
                        extractVideoThumbnail(uri)?.let { bitmap ->
                            ivPhotoPreview.setImageBitmap(bitmap)
                        } ?: run {
                            // Si falla, mostrar icono
                            ivPhotoPreview.setImageResource(R.drawable.ic_video)
                            ivPhotoPreview.scaleType = android.widget.ImageView.ScaleType.CENTER
                        }
                    }
                    
                    // Click para reproducir video
                    root.setOnClickListener {
                        item.uri?.let { uri ->
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                            intent.setDataAndType(uri, "video/*")
                            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            try {
                                root.context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    root.context,
                                    "No se puede reproducir el video",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
                
                // Botón eliminar
                btnDelete.setOnClickListener {
                    item.onDelete()
                }
            }
        }
        
        private fun extractVideoThumbnail(uri: Uri): Bitmap? {
            val retriever = MediaMetadataRetriever()
            return try {
                retriever.setDataSource(binding.root.context, uri)
                // Extraer frame en 1 segundo (1,000,000 microsegundos)
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } else {
                    @Suppress("DEPRECATION")
                    retriever.frameAtTime
                }
                retriever.release()
                bitmap
            } catch (e: Exception) {
                retriever.release()
                null
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<PendingEvidenceItem>() {
        override fun areItemsTheSame(oldItem: PendingEvidenceItem, newItem: PendingEvidenceItem): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: PendingEvidenceItem, newItem: PendingEvidenceItem): Boolean {
            return oldItem == newItem
        }
    }
}
