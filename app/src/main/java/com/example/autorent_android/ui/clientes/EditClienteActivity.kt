package com.example.autorent_android.ui.clientes

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.autorent_android.databinding.ActivityEditClienteBinding
import com.example.autorent_android.model.Cliente
import com.example.autorent_android.model.ClienteCreate
import com.example.autorent_android.viewmodel.ClientesViewModel

class EditClienteActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditClienteBinding
    private val vm: ClientesViewModel by viewModels()
    private var cliente: Cliente? = null
    private var isCreateMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        cliente = intent.getSerializableExtra("cliente") as? Cliente
        isCreateMode = cliente == null
        supportActionBar?.title = if (isCreateMode) "Nuevo cliente" else "Editar cliente"

        val c = cliente
        binding.etNombre.setText(c?.nombre ?: "Nombre")
        binding.etApellido.setText(c?.apellido ?: "Apellido")
        binding.etEmail.setText(c?.email ?: "email@example.com")
        binding.etTelefono.setText(c?.telefono ?: "")
        binding.etDireccion.setText(c?.direccion ?: "")
        binding.etDni.setText(c?.dniPasaporte ?: "")
        binding.tvFechaRegistro.text = "Fecha registro: ${c?.fechaRegistro ?: "-"}"

        binding.btnGuardarCliente.setOnClickListener {
            val nombre = binding.etNombre.text?.toString()?.trim()
            val apellido = binding.etApellido.text?.toString()?.trim()
            val email = binding.etEmail.text?.toString()?.trim()

            if (nombre.isNullOrEmpty()) {
                binding.etNombre.error = "Nombre obligatorio"
                return@setOnClickListener
            }
            if (apellido.isNullOrEmpty()) {
                binding.etApellido.error = "Apellido obligatorio"
                return@setOnClickListener
            }
            if (email.isNullOrEmpty()) {
                binding.etEmail.error = "Email obligatorio"
                return@setOnClickListener
            }

            binding.btnGuardarCliente.isEnabled = false

            if (isCreateMode) {
                val create = ClienteCreate(
                    nombre = nombre,
                    apellido = apellido,
                    email = email,
                    telefono = binding.etTelefono.text?.toString()?.takeIf { it.isNotBlank() },
                    direccion = binding.etDireccion.text?.toString()?.takeIf { it.isNotBlank() },
                    dniPasaporte = binding.etDni.text?.toString()?.takeIf { it.isNotBlank() }
                )
                vm.crearCliente(create) { success, created, msg ->
                    runOnUiThread {
                        binding.btnGuardarCliente.isEnabled = true
                        if (success && created != null) {
                            Toast.makeText(this, "Cliente creado", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("cliente_creado", created)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        } else {
                            Toast.makeText(this, "Error: ${msg ?: "desconocido"}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } else {
                val cl = cliente ?: run {
                    Toast.makeText(this, "Cliente inválido", Toast.LENGTH_SHORT).show()
                    binding.btnGuardarCliente.isEnabled = true
                    return@setOnClickListener
                }
                cl.nombre = nombre
                cl.apellido = apellido
                cl.email = email
                cl.telefono = binding.etTelefono.text?.toString()?.takeIf { it.isNotBlank() }
                cl.direccion = binding.etDireccion.text?.toString()?.takeIf { it.isNotBlank() }
                cl.dniPasaporte = binding.etDni.text?.toString()?.takeIf { it.isNotBlank() }

                vm.actualizarCliente(cl) { success, msg ->
                    runOnUiThread {
                        binding.btnGuardarCliente.isEnabled = true
                        if (success) {
                            Toast.makeText(this, "Cliente actualizado", Toast.LENGTH_SHORT).show()
                            val resultIntent = Intent().apply {
                                putExtra("cliente_actualizado", cl)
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