package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Vehiculo(
    @SerializedName("id") val id: Int,
    @SerializedName("matricula") var matricula: String? = null,
    @SerializedName("vin") var vin: String? = null,
    @SerializedName("modelo_id") var modeloId: Int? = null,
    @SerializedName("color") var color: String? = null,
    @SerializedName("kilometraje") var kilometraje: Int? = null,
    @SerializedName("estado") var estado: String? = null,
    @SerializedName("precio_dia") var precioDia: Double? = null,
    @SerializedName("ubicacion") var ubicacion: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null
) : Serializable