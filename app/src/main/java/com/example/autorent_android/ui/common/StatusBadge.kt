package com.example.autorent_android.ui.common

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.autorent_android.R

object StatusBadge {
    fun apply(textView: TextView, status: String?, context: Context) {
        val s = status?.lowercase() ?: "desconocido"
        textView.text = s
        val bg = GradientDrawable().apply {
            cornerRadius = context.resources.displayMetrics.density * 12 // 12dp
            setColor(when (s) {
                "disponible" -> ContextCompat.getColor(context, R.color.accent_green)
                "reservado" -> ContextCompat.getColor(context, R.color.accent_blue)
                "alquilado", "activa" -> ContextCompat.getColor(context, R.color.accent_blue)
                "mantenimiento" -> ContextCompat.getColor(context, R.color.warning)
                "cancelada" -> ContextCompat.getColor(context, R.color.danger)
                else -> ContextCompat.getColor(context, android.R.color.darker_gray)
            })
        }
        textView.background = bg
        textView.setTextColor(ContextCompat.getColor(context, android.R.color.white))
        textView.setPadding(12, 6, 12, 6)
    }
}