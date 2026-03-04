package com.example.autorent_android.ui.vehiculos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autorent_android.R
import com.example.autorent_android.model.Vehiculo

class VehiculoAdapter(
    private var items: List<Vehiculo> = emptyList(),
    private val onEdit: (Vehiculo) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<VehiculoAdapter.VehiculoVH>() {

    inner class VehiculoVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvId)
        val tvMatricula: TextView = view.findViewById(R.id.tvMatricula)
        val tvMarcaModelo: TextView = view.findViewById(R.id.tvMarcaModelo)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val btnEditar: Button = view.findViewById(R.id.btnEditarVehiculo)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarVehiculo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehiculoVH {
        val v: View = LayoutInflater.from(parent.context).inflate(R.layout.item_vehiculo, parent, false)
        return VehiculoVH(v)
    }

    override fun onBindViewHolder(holder: VehiculoVH, position: Int) {
        val v: Vehiculo = items[position]

        holder.tvId.text = v.id.toString()
        holder.tvMatricula.text = v.matricula ?: "-"
        // Mostrar marca/modelo si tienes esos campos; aquí usamos modeloId como fallback
        holder.tvMarcaModelo.text = when {
            v.modeloId != null -> "Modelo ID: ${v.modeloId}"
            else -> (v.vin ?: "-")
        }
        holder.tvEstado.text = v.estado ?: "desconocido"

        holder.btnEditar.setOnClickListener { onEdit.invoke(v) }
        holder.btnEliminar.setOnClickListener { onDelete.invoke(v.id) }
    }

    override fun getItemCount(): Int = items.size

    /**
     * Actualiza la lista y notifica al adapter.
     * Se envía una copia nueva para que RecyclerView detecte el cambio.
     */
    fun submitList(newList: List<Vehiculo>) {
        items = newList.toList()
        notifyDataSetChanged()
    }
}