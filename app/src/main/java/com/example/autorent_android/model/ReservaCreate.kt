package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ReservaCreate(
    @SerializedName("cliente_id") val clienteId: Int,
    @SerializedName("vehiculo_id") val vehiculoId: Int,
    @SerializedName("empleado_id") val empleadoId: Int? = null,
    @SerializedName("fecha_inicio") val fechaInicio: String,
    @SerializedName("fecha_fin") val fechaFin: String,
    @SerializedName("estado") val estado: String = "pendiente",
    @SerializedName("total_estimado") val totalEstimado: Double? = null,
    @SerializedName("notas") val notas: String? = null
) : Serializable