package com.example.autorent_android.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.autorent_android.model.Reserva
import com.example.autorent_android.model.ReservaCreate
import com.example.autorent_android.repository.ReservasRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReservasViewModel : ViewModel() {
    private val repo = ReservasRepository()

    private val _reservas = MutableLiveData<List<Reserva>>(emptyList())
    val reservas: LiveData<List<Reserva>> = _reservas

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadReservas() {
        _loading.value = true
        repo.fetchReservas().enqueue(object : Callback<List<Reserva>> {
            override fun onResponse(call: Call<List<Reserva>>, response: Response<List<Reserva>>) {
                _loading.value = false
                if (response.isSuccessful) _reservas.value = response.body() ?: emptyList()
                else _error.value = "Error ${response.code()}"
            }
            override fun onFailure(call: Call<List<Reserva>>, t: Throwable) {
                _loading.value = false
                _error.value = t.message
            }
        })
    }

    fun eliminarReserva(id: Int, onComplete: (() -> Unit)? = null) {
        repo.deleteReserva(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                onComplete?.invoke()
                loadReservas()
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _error.value = t.message
            }
        })
    }

    fun actualizarReserva(reserva: Reserva, onResult: (success: Boolean, msg: String?) -> Unit) {
        _loading.value = true
        repo.updateReserva(reserva) { result ->
            _loading.postValue(false)
            result.onSuccess {
                onResult(true, null)
                loadReservas()
            }
            result.onFailure { t ->
                onResult(false, t.message ?: "Error al actualizar")
            }
        }
    }

    fun crearReserva(reservaCreate: ReservaCreate, onResult: (success: Boolean, created: Reserva?, msg: String?) -> Unit) {
        _loading.value = true
        repo.createReserva(reservaCreate) { result ->
            _loading.postValue(false)
            result.onSuccess { created ->
                onResult(true, created, null)
                val current = _reservas.value?.toMutableList() ?: mutableListOf()
                current.add(0, created)
                _reservas.postValue(current.toList())
            }
            result.onFailure { t ->
                onResult(false, null, t.message ?: "Error al crear")
            }
        }
    }
}