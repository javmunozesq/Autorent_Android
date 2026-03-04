package com.example.autorent_android.ui.clientes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autorent_android.R
import com.example.autorent_android.model.Cliente

class ClienteAdapter(
    private var items: List<Cliente> = emptyList(),
    private val onEdit: (Cliente) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ClienteVH>() {

    inner class ClienteVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvClienteId)
        val tvNombre: TextView = view.findViewById(R.id.tvClienteNombre)
        val tvEmail: TextView = view.findViewById(R.id.tvClienteEmail)
        val btnEditar: Button = view.findViewById(R.id.btnEditarCliente)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarCliente)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteVH {
        val v: View = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ClienteVH(v)
    }

    override fun onBindViewHolder(holder: ClienteVH, position: Int) {
        val c: Cliente = items[position]
        holder.tvId.text = c.id.toString()
        holder.tvNombre.text = listOfNotNull(c.nombre, c.apellido).joinToString(" ")
        holder.tvEmail.text = c.email ?: "-"
        holder.btnEditar.setOnClickListener { onEdit.invoke(c) }
        holder.btnEliminar.setOnClickListener { onDelete.invoke(c.id) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Cliente>) {
        items = newList.toList()
        notifyDataSetChanged()
    }
}