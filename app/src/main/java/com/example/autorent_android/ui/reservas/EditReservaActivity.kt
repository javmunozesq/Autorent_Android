package com.example.autorent_android.ui.reservas

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.autorent_android.databinding.ActivityEditReservaBinding
import com.example.autorent_android.model.Cliente
import com.example.autorent_android.model.Reserva
import com.example.autorent_android.model.ReservaCreate
import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.viewmodel.ClientesViewModel
import com.example.autorent_android.viewmodel.ReservasViewModel
import com.example.autorent_android.viewmodel.VehiculosViewModel

class EditReservaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditReservaBinding
    private val vm: ReservasViewModel by viewModels()
    private val clientesVm: ClientesViewModel by viewModels()
    private val vehiculosVm: VehiculosViewModel by viewModels()
    private var reserva: Reserva? = null
    private var isCreateMode: Boolean = false

    private var clientesList: List<Cliente> = emptyList()
    private var vehiculosList: List<Vehiculo> = emptyList()
    private val allowedEstados = setOf("pendiente","confirmada","en_curso","finalizada","cancelada")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditReservaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        reserva = intent.getSerializableExtra("reserva") as? Reserva
        isCreateMode = reserva == null
        supportActionBar?.title = if (isCreateMode) "Nueva reserva" else "Editar reserva"

        // Observers para clientes y vehiculos (llenar spinners)
        clientesVm.clientes.observe(this) { list ->
            clientesList = list
            val labels = list.map { "${it.nombre ?: "-"} ${it.apellido ?: "-"} (id:${it.id})" }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCliente.adapter = adapter
            // seleccionar si editando
            val currentClienteId = reserva?.clienteId
            if (currentClienteId != null) {
                val idx = list.indexOfFirst { it.id == currentClienteId }
                if (idx >= 0) binding.spinnerCliente.setSelection(idx)
            }
        }
        clientesVm.loadClientes()

        vehiculosVm.vehiculos.observe(this) { list ->
            vehiculosList = list
            val labels = list.map { "${it.matricula ?: "-"} (id:${it.id})" }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerVehiculo.adapter = adapter
            val currentVehiculoId = reserva?.vehiculoId
            if (currentVehiculoId != null) {
                val idx = list.indexOfFirst { it.id == currentVehiculoId }
                if (idx >= 0) binding.spinnerVehiculo.setSelection(idx)
            }
        }
        vehiculosVm.loadVehiculos()

        // Rellenar campos
        val r = reserva
        binding.etFechaInicio.setText(r?.fechaInicio ?: "2026-03-10 10:00")
        binding.etFechaFin.setText(r?.fechaFin ?: "2026-03-12 10:00")
        binding.etEstado.setText(r?.estado ?: "pendiente")
        binding.etTotalEstimado.setText(r?.totalEstimado?.toString() ?: "")
        binding.etNotas.setText(r?.notas ?: "")

        binding.btnGuardarReserva.setOnClickListener {
            // Validaciones
            if (clientesList.isEmpty()) {
                Toast.makeText(this, "Cargando clientes, espera un momento", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (vehiculosList.isEmpty()) {
                Toast.makeText(this, "Cargando vehículos, espera un momento", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val clienteIdx = binding.spinnerCliente.selectedItemPosition
            val vehiculoIdx = binding.spinnerVehiculo.selectedItemPosition
            if (clienteIdx < 0 || clienteIdx >= clientesList.size) {
                Toast.makeText(this, "Selecciona un cliente válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (vehiculoIdx < 0 || vehiculoIdx >= vehiculosList.size) {
                Toast.makeText(this, "Selecciona un vehículo válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val clienteId = clientesList[clienteIdx].id
            val vehiculoId = vehiculosList[vehiculoIdx].id

            val fechaInicio = binding.etFechaInicio.text?.toString()?.trim()
            val fechaFin = binding.etFechaFin.text?.toString()?.trim()
            val estado = binding.etEstado.text?.toString()?.trim()?.lowercase()
            val total = binding.etTotalEstimado.text?.toString()?.toDoubleOrNull()
            val notas = binding.etNotas.text?.toString()?.takeIf { it.isNotBlank() }

            if (fechaInicio.isNullOrEmpty()) {
                binding.etFechaInicio.error = "Fecha inicio obligatoria"
                return@setOnClickListener
            }
            if (fechaFin.isNullOrEmpty()) {
                binding.etFechaFin.error = "Fecha fin obligatoria"
                return@setOnClickListener
            }
            if (estado == null || estado !in allowedEstados) {
                binding.etEstado.error = "Estado inválido"
                return@setOnClickListener
            }

            binding.btnGuardarReserva.isEnabled = false

            if (isCreateMode) {
                val create = ReservaCreate(
                    clienteId = clienteId,
                    vehiculoId = vehiculoId,
                    empleadoId = null,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin,
                    estado = estado,
                    totalEstimado = total,
                    notas = notas
                )
                vm.crearReserva(create) { success, created, msg ->
                    runOnUiThread {
                        binding.btnGuardarReserva.isEnabled = true
                        if (success && created != null) {
                            Toast.makeText(this, "Reserva creada", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("reserva_creada", created)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        } else {
                            Toast.makeText(this, "Error: ${msg ?: "desconocido"}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } else {
                val existing = reserva ?: run {
                    Toast.makeText(this, "Reserva inválida", Toast.LENGTH_SHORT).show()
                    binding.btnGuardarReserva.isEnabled = true
                    return@setOnClickListener
                }
                existing.clienteId = clienteId
                existing.vehiculoId = vehiculoId
                existing.fechaInicio = fechaInicio
                existing.fechaFin = fechaFin
                existing.estado = estado
                existing.totalEstimado = total
                existing.notas = notas

                vm.actualizarReserva(existing) { success, msg ->
                    runOnUiThread {
                        binding.btnGuardarReserva.isEnabled = true
                        if (success) {
                            Toast.makeText(this, "Reserva actualizada", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("reserva_actualizada", existing)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        } else {
                            Toast.makeText(this, "Error: ${msg ?: "desconocido"}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}