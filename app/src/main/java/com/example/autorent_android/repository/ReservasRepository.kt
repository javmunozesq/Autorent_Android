package com.example.autorent_android.repository

import com.example.autorent_android.model.Reserva
import com.example.autorent_android.model.ReservaCreate
import com.example.autorent_android.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReservasRepository {
    private val api = RetrofitClient.api

    fun fetchReservas(): Call<List<Reserva>> = api.getReservas()

    fun deleteReserva(id: Int): Call<Void> = api.deleteReserva(id)

    fun updateReserva(reserva: Reserva, cb: (Result<Reserva>) -> Unit) {
        api.updateReserva(reserva.id, reserva).enqueue(object : Callback<Reserva> {
            override fun onResponse(call: Call<Reserva>, response: Response<Reserva>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try { response.errorBody()?.string() ?: "Error ${response.code()}" } catch (e: Exception) { "Error ${response.code()}" }
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Reserva>, t: Throwable) {
                cb(Result.failure(t))
            }
        })
    }

    fun createReserva(reservaCreate: ReservaCreate, cb: (Result<Reserva>) -> Unit) {
        api.createReserva(reservaCreate).enqueue(object : Callback<Reserva> {
            override fun onResponse(call: Call<Reserva>, response: Response<Reserva>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try { response.errorBody()?.string() ?: "Error ${response.code()}" } catch (e: Exception) { "Error ${response.code()}" }
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Reserva>, t: Throwable) {
                cb(Result.failure(t))
            }
        })
    }
}