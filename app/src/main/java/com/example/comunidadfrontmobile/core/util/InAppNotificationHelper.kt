package com.example.comunidadfrontmobile.core.util

import android.app.Activity
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.comunidad.mobile.R

object InAppNotificationHelper {
    
    fun showInAppNotification(
        activity: Activity,
        title: String,
        message: String,
        durationMs: Long = 4000
    ) {
        val rootView = activity.findViewById<View>(android.R.id.content)
        
        // Crear vista personalizada para la notificación
        val notificationView = LayoutInflater.from(activity).inflate(
            R.layout.layout_in_app_notification,
            null
        )
        
        val tvTitle = notificationView.findViewById<TextView>(R.id.tvNotificationTitle)
        val tvMessage = notificationView.findViewById<TextView>(R.id.tvNotificationMessage)
        val cardView = notificationView.findViewById<MaterialCardView>(R.id.cardNotification)
        
        tvTitle.text = title
        tvMessage.text = message
        
        // Agregar al root view
        val layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP
            topMargin = 16
            leftMargin = 16
            rightMargin = 16
        }
        
        if (rootView is FrameLayout) {
            rootView.addView(notificationView, layoutParams)
            
            // Animar entrada
            notificationView.alpha = 0f
            notificationView.translationY = -100f
            notificationView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .start()
            
            // Auto-ocultar después del tiempo especificado
            notificationView.postDelayed({
                notificationView.animate()
                    .alpha(0f)
                    .translationY(-100f)
                    .setDuration(300)
                    .withEndAction {
                        rootView.removeView(notificationView)
                    }
                    .start()
            }, durationMs)
            
            // Click para cerrar
            cardView.setOnClickListener {
                notificationView.animate()
                    .alpha(0f)
                    .translationY(-100f)
                    .setDuration(200)
                    .withEndAction {
                        rootView.removeView(notificationView)
                    }
                    .start()
            }
        }
    }
}
