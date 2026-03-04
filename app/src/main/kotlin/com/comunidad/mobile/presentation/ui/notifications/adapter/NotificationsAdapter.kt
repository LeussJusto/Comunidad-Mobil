package com.comunidad.mobile.presentation.ui.notifications.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.comunidad.mobile.databinding.ItemNotificationBinding
import com.example.comunidadfrontmobile.domain.model.Notification
import java.text.SimpleDateFormat
import java.util.*

class NotificationsAdapter(
    private val onNotificationClick: (Notification) -> Unit
) : ListAdapter<NotificationItem, NotificationsAdapter.NotificationViewHolder>(NotificationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NotificationViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationItem) {
            when (item) {
                is NotificationItem.Header -> {
                    binding.tvSectionHeader.visibility = View.VISIBLE
                    binding.tvSectionHeader.text = item.title
                    binding.cardNotification.visibility = View.GONE
                }
                is NotificationItem.NotificationData -> {
                    binding.tvSectionHeader.visibility = View.GONE
                    binding.cardNotification.visibility = View.VISIBLE
                    
                    val notification = item.notification
                    binding.tvNotificationTitle.text = notification.title
                    binding.tvNotificationMessage.text = notification.message
                    binding.tvNotificationDate.text = notification.date
                    
                    // Cambiar opacidad según estado de lectura
                    if (notification.isRead) {
                        // Notificación leída - más opaco
                        binding.cardNotification.alpha = 0.6f
                        binding.cardNotification.elevation = 1f
                    } else {
                        // Notificación no leída - blanco intenso
                        binding.cardNotification.alpha = 1.0f
                        binding.cardNotification.elevation = 4f
                    }
                    
                    binding.cardNotification.setOnClickListener {
                        onNotificationClick(notification)
                    }
                }
            }
        }
    }

    private class NotificationDiffCallback : DiffUtil.ItemCallback<NotificationItem>() {
        override fun areItemsTheSame(oldItem: NotificationItem, newItem: NotificationItem): Boolean {
            return when {
                oldItem is NotificationItem.Header && newItem is NotificationItem.Header ->
                    oldItem.title == newItem.title
                oldItem is NotificationItem.NotificationData && newItem is NotificationItem.NotificationData ->
                    oldItem.notification.id == newItem.notification.id
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: NotificationItem, newItem: NotificationItem): Boolean {
            return oldItem == newItem
        }
    }
}

sealed class NotificationItem {
    data class Header(val title: String) : NotificationItem()
    data class NotificationData(val notification: Notification) : NotificationItem()
}
