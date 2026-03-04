package com.example.autorent_android.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.autorent_android.model.Cliente
import com.example.autorent_android.model.ClienteCreate
import com.example.autorent_android.repository.ClientesRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClientesViewModel : ViewModel() {
    private val repo = ClientesRepository()

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadClientes() {
        _loading.value = true
        repo.fetchClientes().enqueue(object : Callback<List<Cliente>> {
            override fun onResponse(call: Call<List<Cliente>>, response: Response<List<Cliente>>) {
                _loading.value = false
                if (response.isSuccessful) _clientes.value = response.body() ?: emptyList()
                else _error.value = "Error ${response.code()}"
            }
            override fun onFailure(call: Call<List<Cliente>>, t: Throwable) {
                _loading.value = false
                _error.value = t.message
            }
        })
    }

    fun eliminarCliente(id: Int, onComplete: (() -> Unit)? = null) {
        repo.deleteCliente(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                onComplete?.invoke()
                loadClientes()
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _error.value = t.message
            }
        })
    }

    fun actualizarCliente(cliente: Cliente, onResult: (success: Boolean, msg: String?) -> Unit) {
        _loading.value = true
        repo.updateCliente(cliente) { result ->
            _loading.postValue(false)
            result.onSuccess {
                onResult(true, null)
                loadClientes()
            }
            result.onFailure { t ->
                onResult(false, t.message ?: "Error al actualizar")
            }
        }
    }

    fun crearCliente(clienteCreate: ClienteCreate, onResult: (success: Boolean, created: Cliente?, msg: String?) -> Unit) {
        _loading.value = true
        repo.createCliente(clienteCreate) { result ->
            _loading.postValue(false)
            result.onSuccess { created ->
                onResult(true, created, null)
                val current = _clientes.value?.toMutableList() ?: mutableListOf()
                current.add(0, created)
                _clientes.postValue(current.toList())
            }
            result.onFailure { t ->
                onResult(false, null, t.message ?: "Error al crear")
            }
        }
    }
}