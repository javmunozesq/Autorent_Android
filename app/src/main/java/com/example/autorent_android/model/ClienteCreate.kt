package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ClienteCreate(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("email") val email: String,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("direccion") val direccion: String? = null,
    @SerializedName("dni_pasaporte") val dniPasaporte: String? = null
) : Serializable