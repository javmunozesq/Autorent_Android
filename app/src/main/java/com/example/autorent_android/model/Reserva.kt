package com.example.autorent_android.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Reserva(
    @SerializedName("id") val id: Int,
    @SerializedName("cliente_id") var clienteId: Int,
    @SerializedName("vehiculo_id") var vehiculoId: Int,
    @SerializedName("empleado_id") var empleadoId: Int? = null,
    @SerializedName("fecha_inicio") var fechaInicio: String,
    @SerializedName("fecha_fin") var fechaFin: String,
    @SerializedName("fecha_reserva") var fechaReserva: String? = null,
    @SerializedName("estado") var estado: String? = "pendiente",
    @SerializedName("total_estimado") var totalEstimado: Double? = null,
    @SerializedName("notas") var notas: String? = null
) : Serializable