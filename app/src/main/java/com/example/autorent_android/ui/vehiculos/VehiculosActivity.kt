package com.example.autorent_android.ui.vehiculos

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.autorent_android.databinding.ActivityVehiculosBinding
import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.viewmodel.VehiculosViewModel

class VehiculosActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVehiculosBinding
    private val vm: VehiculosViewModel by viewModels()
    private lateinit var adapter: VehiculoAdapter
    private lateinit var editLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehiculosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Registrar launcher para editar/crear
        editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // Puede venir "vehiculo_actualizado" o "vehiculo_creado"
                val updated = result.data?.getSerializableExtra("vehiculo_actualizado") as? Vehiculo
                val created = result.data?.getSerializableExtra("vehiculo_creado") as? Vehiculo
                when {
                    updated != null -> actualizarElementoEnLista(updated)
                    created != null -> insertarElementoEnLista(created)
                }
            }
        }

        adapter = VehiculoAdapter(
            emptyList(),
            onEdit = { vehiculo: Vehiculo ->
                val intent = Intent(this, EditVehiculoActivity::class.java)
                intent.putExtra("vehiculo", vehiculo)
                editLauncher.launch(intent)
            },
            onDelete = { id: Int ->
                showConfirmDelete(id)
            }
        )

        binding.recyclerVehiculos.layoutManager = LinearLayoutManager(this)
        binding.recyclerVehiculos.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { vm.loadVehiculos() }

        vm.vehiculos.observe(this) { adapter.submitList(it) }
        vm.loading.observe(this) { binding.swipeRefresh.isRefreshing = it }
        vm.error.observe(this) { it?.let { showError(it) } }

        // FAB para crear nuevo vehículo
        binding.fabAddVehiculo.setOnClickListener {
            val intent = Intent(this, EditVehiculoActivity::class.java)
            // No ponemos extra "vehiculo" -> EditVehiculoActivity interpretará como creación
            editLauncher.launch(intent)
        }

        vm.loadVehiculos()
    }

    private fun showConfirmDelete(id: Int) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage("¿Deseas eliminar el vehículo #$id?")
            .setPositiveButton("Eliminar") { _, _ ->
                vm.eliminarVehiculo(id) { /* opcional: acción tras eliminar */ }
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

    private fun actualizarElementoEnLista(vehiculoActualizado: Vehiculo) {
        val current = vm.vehiculos.value?.toMutableList() ?: return
        val idx = current.indexOfFirst { it.id == vehiculoActualizado.id }
        if (idx >= 0) {
            current[idx] = vehiculoActualizado
            adapter.submitList(current.toList())
        } else {
            current.add(0, vehiculoActualizado)
            adapter.submitList(current.toList())
        }
    }

    private fun insertarElementoEnLista(vehiculoCreado: Vehiculo) {
        val current = vm.vehiculos.value?.toMutableList() ?: mutableListOf()
        current.add(0, vehiculoCreado)
        adapter.submitList(current.toList())
    }

    // Manejar pulsación de la flecha Up en la toolbar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}