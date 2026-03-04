package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class VehiculoCreate(
    @SerializedName("matricula") val matricula: String,
    @SerializedName("vin") val vin: String? = null,
    @SerializedName("modelo_id") val modeloId: Int,
    @SerializedName("color") val color: String? = null,
    @SerializedName("kilometraje") val kilometraje: Int? = 0,
    @SerializedName("estado") val estado: String = "disponible",
    @SerializedName("precio_dia") val precioDia: Double,
    @SerializedName("ubicacion") val ubicacion: String? = null
) : Serializable