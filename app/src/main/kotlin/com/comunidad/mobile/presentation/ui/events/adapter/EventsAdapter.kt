package com.comunidad.mobile.presentation.ui.events.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.databinding.ItemEventCardBinding
import com.example.comunidadfrontmobile.domain.model.Event
import com.example.comunidadfrontmobile.domain.model.EventType
import java.text.SimpleDateFormat
import java.util.*

class EventsAdapter(
    private val onConfirmClick: (Event, Boolean) -> Unit
) : ListAdapter<Event, EventsAdapter.EventViewHolder>(EventDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding, onConfirmClick)
    }
    
    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class EventViewHolder(
        private val binding: ItemEventCardBinding,
        private val onConfirmClick: (Event, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(event: Event) {
            binding.apply {
                tvEventTitle.text = event.title
                tvTypeBadge.text = event.type.displayName
                
                // Formatear fecha y hora
                val dateTime = formatDateTime(event.scheduledDate)
                tvEventDate.text = dateTime.first
                tvEventTime.text = dateTime.second
                
                tvEventLocation.text = event.location ?: "Sin ubicación"
                tvEventParticipants.text = "${event.assignedTo.size} personas"
                tvEventDescription.text = event.description
                
                // Por ahora, todos los eventos no están confirmados
                // TODO: Implementar confirmación de asistencia
                btnConfirmAttendance.visibility = View.VISIBLE
                btnAttendanceConfirmed.visibility = View.GONE
                
                btnConfirmAttendance.setOnClickListener {
                    onConfirmClick(event, true)
                }
            }
        }
        
        private fun formatDateTime(scheduledDate: String): Pair<String, String> {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                
                val date = inputFormat.parse(scheduledDate)
                val formattedDate = date?.let { dateFormat.format(it) } ?: scheduledDate
                val formattedTime = date?.let { timeFormat.format(it) } ?: ""
                
                Pair(formattedDate, formattedTime)
            } catch (e: Exception) {
                Pair(scheduledDate, "")
            }
        }
    }
    
    private class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }
}
