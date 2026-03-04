package com.example.autorent_android.ui.common

import android.content.Context
import androidx.appcompat.app.AlertDialog

object ConfirmDialog {
    fun show(context: Context, title: String, message: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Confirmar") { _, _ -> onConfirm() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}