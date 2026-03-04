package com.example.autorent_android.ui.vehiculos

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.autorent_android.databinding.ActivityEditVehiculoBinding
import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.model.VehiculoCreate
import com.example.autorent_android.viewmodel.VehiculosViewModel

class EditVehiculoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditVehiculoBinding
    private val vm: VehiculosViewModel by viewModels()
    private var vehiculo: Vehiculo? = null
    private var isCreateMode: Boolean = false

    private val allowedEstados = setOf("disponible", "alquilado", "mantenimiento", "reservado")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditVehiculoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        vehiculo = intent.getSerializableExtra("vehiculo") as? Vehiculo
        isCreateMode = vehiculo == null

        if (isCreateMode) {
            supportActionBar?.title = "Nuevo vehículo"
        } else {
            supportActionBar?.title = "Editar vehículo"
        }

        val v = vehiculo
        binding.etMatricula.setText(v?.matricula ?: "1234ABC")
        binding.etVin.setText(v?.vin ?: "VIN0001")
        binding.etModeloId.setText(v?.modeloId?.toString() ?: "1")
        binding.etColor.setText(v?.color ?: "Blanco")
        binding.etKilometraje.setText(v?.kilometraje?.toString() ?: "0")
        binding.etEstado.setText(v?.estado ?: "disponible")
        binding.etPrecioDia.setText(v?.precioDia?.toString() ?: "35.00")
        binding.etUbicacion.setText(v?.ubicacion ?: "Madrid - Centro")
        binding.tvCreatedAt.text = "Creado: ${v?.createdAt ?: "-"}"
        binding.tvUpdatedAt.text = "Última actualización: ${v?.updatedAt ?: "-"}"

        binding.btnGuardarVehiculo.setOnClickListener {
            // Validaciones comunes
            val matricula = binding.etMatricula.text?.toString()?.trim()
            val modeloId = binding.etModeloId.text?.toString()?.toIntOrNull()
            val precioDia = binding.etPrecioDia.text?.toString()?.toDoubleOrNull()
            val estado = binding.etEstado.text?.toString()?.trim()?.lowercase()

            if (matricula.isNullOrEmpty()) {
                binding.etMatricula.error = "La matrícula es obligatoria"
                return@setOnClickListener
            }
            if (modeloId == null || modeloId <= 0) {
                binding.etModeloId.error = "Modelo Id válido obligatorio"
                return@setOnClickListener
            }
            if (precioDia == null || precioDia <= 0.0) {
                binding.etPrecioDia.error = "Precio por día válido obligatorio"
                return@setOnClickListener
            }
            if (estado == null || estado !in allowedEstados) {
                binding.etEstado.error = "Estado inválido"
                return@setOnClickListener
            }

            binding.btnGuardarVehiculo.isEnabled = false

            if (isCreateMode) {
                val create = VehiculoCreate(
                    matricula = matricula,
                    vin = binding.etVin.text?.toString()?.takeIf { it.isNotBlank() },
                    modeloId = modeloId,
                    color = binding.etColor.text?.toString()?.takeIf { it.isNotBlank() },
                    kilometraje = binding.etKilometraje.text?.toString()?.toIntOrNull() ?: 0,
                    estado = estado,
                    precioDia = precioDia,
                    ubicacion = binding.etUbicacion.text?.toString()?.takeIf { it.isNotBlank() }
                )

                vm.crearVehiculo(create) { success, created, msg ->
                    runOnUiThread {
                        binding.btnGuardarVehiculo.isEnabled = true
                        if (success && created != null) {
                            Toast.makeText(this, "Vehículo creado", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("vehiculo_creado", created)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        } else {
                            Toast.makeText(this, "Error: ${msg ?: "desconocido"}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } else {
                // editar: actualizamos el objeto local y llamamos a actualizar
                val veh = vehiculo ?: run {
                    Toast.makeText(this, "Vehículo inválido", Toast.LENGTH_SHORT).show()
                    binding.btnGuardarVehiculo.isEnabled = true
                    return@setOnClickListener
                }
                veh.matricula = matricula
                veh.vin = binding.etVin.text?.toString()?.takeIf { it.isNotBlank() }
                veh.modeloId = modeloId
                veh.color = binding.etColor.text?.toString()?.takeIf { it.isNotBlank() }
                veh.kilometraje = binding.etKilometraje.text?.toString()?.toIntOrNull() ?: 0
                veh.estado = estado
                veh.precioDia = precioDia
                veh.ubicacion = binding.etUbicacion.text?.toString()?.takeIf { it.isNotBlank() }

                vm.actualizarVehiculo(veh) { success, msg ->
                    runOnUiThread {
                        binding.btnGuardarVehiculo.isEnabled = true
                        if (success) {
                            Toast.makeText(this, "Vehículo actualizado", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("vehiculo_actualizado", veh)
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