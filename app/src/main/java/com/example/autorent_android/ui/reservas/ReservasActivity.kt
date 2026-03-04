package com.example.autorent_android.ui.reservas

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.autorent_android.databinding.ActivityReservasBinding
import com.example.autorent_android.model.Reserva
import com.example.autorent_android.viewmodel.ReservasViewModel

class ReservasActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReservasBinding
    private val vm: ReservasViewModel by viewModels()
    private lateinit var adapter: ReservaAdapter
    private lateinit var editLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReservasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val updated = result.data?.getSerializableExtra("reserva_actualizada") as? Reserva
                val created = result.data?.getSerializableExtra("reserva_creada") as? Reserva
                when {
                    updated != null -> actualizarElementoEnLista(updated)
                    created != null -> insertarElementoEnLista(created)
                }
            }
        }

        adapter = ReservaAdapter(
            emptyList(),
            onEdit = { reserva: Reserva ->
                val intent = Intent(this, EditReservaActivity::class.java)
                intent.putExtra("reserva", reserva)
                editLauncher.launch(intent)
            },
            onDelete = { id: Int ->
                showConfirmDelete(id)
            }
        )

        binding.recyclerReservas.layoutManager = LinearLayoutManager(this)
        binding.recyclerReservas.adapter = adapter

        binding.swipeRefreshReservas.setOnRefreshListener { vm.loadReservas() }

        vm.reservas.observe(this) { adapter.submitList(it) }
        vm.loading.observe(this) { binding.swipeRefreshReservas.isRefreshing = it }
        vm.error.observe(this) { it?.let { showError(it) } }

        binding.fabAddReserva.setOnClickListener {
            val intent = Intent(this, EditReservaActivity::class.java)
            editLauncher.launch(intent)
        }

        vm.loadReservas()
    }

    private fun showConfirmDelete(id: Int) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage("¿Deseas eliminar la reserva #$id?")
            .setPositiveButton("Eliminar") { _, _ ->
                vm.eliminarReserva(id) { /* opcional */ }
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

    private fun actualizarElementoEnLista(reservaActualizada: Reserva) {
        val current = vm.reservas.value?.toMutableList() ?: return
        val idx = current.indexOfFirst { it.id == reservaActualizada.id }
        if (idx >= 0) {
            current[idx] = reservaActualizada
            adapter.submitList(current.toList())
        } else {
            current.add(0, reservaActualizada)
            adapter.submitList(current.toList())
        }
    }

    private fun insertarElementoEnLista(reservaCreada: Reserva) {
        val current = vm.reservas.value?.toMutableList() ?: mutableListOf()
        current.add(0, reservaCreada)
        adapter.submitList(current.toList())
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}