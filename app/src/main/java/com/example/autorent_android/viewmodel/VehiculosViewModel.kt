package com.example.autorent_android.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.model.VehiculoCreate
import com.example.autorent_android.repository.VehiculosRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VehiculosViewModel : ViewModel() {
    private val repo = VehiculosRepository()

    private val _vehiculos = MutableLiveData<List<Vehiculo>>(emptyList())
    val vehiculos: LiveData<List<Vehiculo>> = _vehiculos

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadVehiculos() {
        _loading.value = true
        repo.fetchVehiculos().enqueue(object : Callback<List<Vehiculo>> {
            override fun onResponse(call: Call<List<Vehiculo>>, response: Response<List<Vehiculo>>) {
                _loading.value = false
                if (response.isSuccessful) _vehiculos.value = response.body() ?: emptyList()
                else _error.value = "Error ${response.code()}"
            }
            override fun onFailure(call: Call<List<Vehiculo>>, t: Throwable) {
                _loading.value = false
                _error.value = t.message
            }
        })
    }

    fun eliminarVehiculo(id: Int, onComplete: (() -> Unit)? = null) {
        repo.deleteVehiculo(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                onComplete?.invoke()
                loadVehiculos()
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _error.value = t.message
            }
        })
    }

    fun actualizarVehiculo(vehiculo: Vehiculo, onResult: (success: Boolean, msg: String?) -> Unit) {
        _loading.value = true
        repo.updateVehiculo(vehiculo) { result ->
            _loading.postValue(false)
            result.onSuccess {
                onResult(true, null)
                loadVehiculos()
            }
            result.onFailure { t ->
                onResult(false, t.message ?: "Error al actualizar")
            }
        }
    }

    fun crearVehiculo(vehiculoCreate: VehiculoCreate, onResult: (success: Boolean, created: Vehiculo?, msg: String?) -> Unit) {
        _loading.value = true
        repo.createVehiculo(vehiculoCreate) { result ->
            _loading.postValue(false)
            result.onSuccess { created ->
                onResult(true, created, null)
                val current = _vehiculos.value?.toMutableList() ?: mutableListOf()
                current.add(0, created)
                _vehiculos.postValue(current.toList())
            }
            result.onFailure { t ->
                onResult(false, null, t.message ?: "Error al crear")
            }
        }
    }
}