package com.example.autorent_android.ui.clientes

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.autorent_android.databinding.ActivityClientesBinding
import com.example.autorent_android.model.Cliente
import com.example.autorent_android.viewmodel.ClientesViewModel

class ClientesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityClientesBinding
    private val vm: ClientesViewModel by viewModels()
    private lateinit var adapter: ClienteAdapter
    private lateinit var editLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClientesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val updated = result.data?.getSerializableExtra("cliente_actualizado") as? Cliente
                val created = result.data?.getSerializableExtra("cliente_creado") as? Cliente
                when {
                    updated != null -> actualizarElementoEnLista(updated)
                    created != null -> insertarElementoEnLista(created)
                }
            }
        }

        adapter = ClienteAdapter(
            emptyList(),
            onEdit = { cliente: Cliente ->
                val intent = Intent(this, EditClienteActivity::class.java)
                intent.putExtra("cliente", cliente)
                editLauncher.launch(intent)
            },
            onDelete = { id: Int ->
                showConfirmDelete(id)
            }
        )

        binding.recyclerClientes.layoutManager = LinearLayoutManager(this)
        binding.recyclerClientes.adapter = adapter

        binding.swipeRefreshClientes.setOnRefreshListener { vm.loadClientes() }

        vm.clientes.observe(this) { adapter.submitList(it) }
        vm.loading.observe(this) { binding.swipeRefreshClientes.isRefreshing = it }
        vm.error.observe(this) { it?.let { showError(it) } }

        binding.fabAddCliente.setOnClickListener {
            val intent = Intent(this, EditClienteActivity::class.java)
            editLauncher.launch(intent)
        }

        vm.loadClientes()
    }

    private fun showConfirmDelete(id: Int) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage("¿Deseas eliminar el cliente #$id?")
            .setPositiveButton("Eliminar") { _, _ ->
                vm.eliminarCliente(id) { /* opcional */ }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showError(msg: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun actualizarElementoEnLista(clienteActualizado: Cliente) {
        val current = vm.clientes.value?.toMutableList() ?: return
        val idx = current.indexOfFirst { it.id == clienteActualizado.id }
        if (idx >= 0) {
            current[idx] = clienteActualizado
            adapter.submitList(current.toList())
        } else {
            current.add(0, clienteActualizado)
            adapter.submitList(current.toList())
        }
    }

    private fun insertarElementoEnLista(clienteCreado: Cliente) {
        val current = vm.clientes.value?.toMutableList() ?: mutableListOf()
        current.add(0, clienteCreado)
        adapter.submitList(current.toList())
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}