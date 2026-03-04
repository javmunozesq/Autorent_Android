package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Cliente(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") var nombre: String?,
    @SerializedName("apellido") var apellido: String?,
    @SerializedName("email") var email: String?,
    @SerializedName("telefono") var telefono: String?,
    @SerializedName("direccion") var direccion: String?,
    @SerializedName("dni_pasaporte") var dniPasaporte: String?,
    @SerializedName("fecha_registro") var fechaRegistro: String?
) : Serializable