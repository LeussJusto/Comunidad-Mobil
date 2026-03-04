package com.comunidad.mobile.presentation.ui.tasks.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.databinding.ItemTaskCardBinding
import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.model.TaskStatus
import java.text.SimpleDateFormat
import java.util.*

class TasksAdapter(
    private val onTaskClick: (Task) -> Unit
) : ListAdapter<Task, TasksAdapter.TaskViewHolder>(TaskDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding, onTaskClick)
    }
    
    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class TaskViewHolder(
        private val binding: ItemTaskCardBinding,
        private val onTaskClick: (Task) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(task: Task) {
            binding.apply {
                tvTaskTitle.text = task.title
                
                // Formatear fecha y hora
                val dateTime = formatDateTime(task.scheduledDate)
                tvDate.text = dateTime
                
                tvLocation.text = task.location ?: "Sin ubicación"
                tvProgress.text = "${task.progress}%"
                progressBar.progress = task.progress
                
                // Mostrar/ocultar indicador de prioridad
                viewPriorityIndicator.visibility = if (task.isEmergency) View.VISIBLE else View.GONE
                
                // Mostrar/ocultar badge de emergencia
                tvEmergencyBadge.visibility = if (task.isEmergency) View.VISIBLE else View.GONE
                
                // Configurar badge de estado
                tvStatusBadge.text = task.status.displayName
                
                // Click en el card completo
                root.setOnClickListener {
                    onTaskClick(task)
                }
                
                // Click en el botón de ver detalles
                btnAction.setOnClickListener {
                    onTaskClick(task)
                }
            }
        }
        
        private fun formatDateTime(scheduledDate: String?): String {
            if (scheduledDate == null) return "Sin fecha programada"
            
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy\nHH:mm", Locale.getDefault())
                val date = inputFormat.parse(scheduledDate)
                date?.let { outputFormat.format(it) } ?: scheduledDate
            } catch (e: Exception) {
                scheduledDate
            }
        }
    }
    
    private class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
