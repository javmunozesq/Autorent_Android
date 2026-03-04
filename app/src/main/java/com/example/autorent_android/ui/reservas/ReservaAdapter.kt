package com.example.autorent_android.ui.reservas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autorent_android.R
import com.example.autorent_android.model.Reserva

class ReservaAdapter(
    private var items: List<Reserva> = emptyList(),
    private val onEdit: (Reserva) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<ReservaAdapter.ReservaVH>() {

    inner class ReservaVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvReservaId)
        val tvDetalle: TextView = view.findViewById(R.id.tvReservaDetalle)
        val tvEstado: TextView = view.findViewById(R.id.tvReservaEstado)
        val btnEditar: Button = view.findViewById(R.id.btnEditarReserva)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarReserva)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservaVH {
        val v: View = LayoutInflater.from(parent.context).inflate(R.layout.item_reserva, parent, false)
        return ReservaVH(v)
    }

    override fun onBindViewHolder(holder: ReservaVH, position: Int) {
        val r: Reserva = items[position]
        holder.tvId.text = "#${r.id}"
        holder.tvDetalle.text = "Cliente: ${r.clienteId} — Vehículo: ${r.vehiculoId}\n${r.fechaInicio} → ${r.fechaFin}\nTotal: ${r.totalEstimado ?: "-"}"
        holder.tvEstado.text = r.estado ?: "pendiente"
        holder.btnEditar.setOnClickListener { onEdit.invoke(r) }
        holder.btnEliminar.setOnClickListener { onDelete.invoke(r.id) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Reserva>) {
        items = newList.toList()
        notifyDataSetChanged()
    }
}