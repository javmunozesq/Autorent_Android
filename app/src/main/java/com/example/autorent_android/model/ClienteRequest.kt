package com.example.autorent_android.model

data class ClienteRequest(
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String?,
    val direccion: String?
)