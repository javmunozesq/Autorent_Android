package com.example.autorent_android

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.autorent_android.databinding.ActivityMainBinding
import com.example.autorent_android.databinding.ActivityVehiculosBinding
import com.example.autorent_android.databinding.ActivityReservasBinding
import com.example.autorent_android.databinding.ActivityClientesBinding
import com.example.autorent_android.ui.vehiculos.VehiculosActivity
import com.example.autorent_android.ui.reservas.ReservasActivity
import com.example.autorent_android.ui.clientes.ClientesActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar title already in layout; si quieres usar supportActionBar:
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.btnVehiculos.setOnClickListener {
            startActivity(Intent(this, VehiculosActivity::class.java))
        }

        binding.btnReservas.setOnClickListener {
            startActivity(Intent(this, ReservasActivity::class.java))
        }

        binding.btnClientes.setOnClickListener {
            startActivity(Intent(this, ClientesActivity::class.java))
        }

        binding.btnNuevoVehiculo.setOnClickListener {
            // Si tienes Activity para crear vehículo, lanza aquí. Por ahora abrimos Vehiculos.
            startActivity(Intent(this, VehiculosActivity::class.java))
        }

        binding.btnRefrescar.setOnClickListener {
            // Acción simple: relanzar la activity actual para forzar recarga de datos
            recreate()
        }
    }
}