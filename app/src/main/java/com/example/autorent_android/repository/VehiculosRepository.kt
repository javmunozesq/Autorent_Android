package com.example.autorent_android.repository

import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.model.VehiculoCreate
import com.example.autorent_android.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VehiculosRepository {
    private val api = RetrofitClient.api

    fun fetchVehiculos(): Call<List<Vehiculo>> = api.getVehiculos()

    fun deleteVehiculo(id: Int): Call<Void> = api.deleteVehiculo(id)

    fun updateVehiculo(vehiculo: Vehiculo, cb: (Result<Vehiculo>) -> Unit) {
        api.updateVehiculo(vehiculo.id, vehiculo).enqueue(object : Callback<Vehiculo> {
            override fun onResponse(call: Call<Vehiculo>, response: Response<Vehiculo>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try { response.errorBody()?.string() ?: "Error ${response.code()}" } catch (e: Exception) { "Error ${response.code()}" }
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Vehiculo>, t: Throwable) {
                cb(Result.failure(t))
            }
        })
    }

    fun createVehiculo(vehiculoCreate: VehiculoCreate, cb: (Result<Vehiculo>) -> Unit) {
        api.createVehiculo(vehiculoCreate).enqueue(object : Callback<Vehiculo> {
            override fun onResponse(call: Call<Vehiculo>, response: Response<Vehiculo>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try {
                        response.errorBody()?.string() ?: "Error ${response.code()}"
                    } catch (e: Exception) {
                        "Error ${response.code()}"
                    }
                    // Logcat
                    android.util.Log.e("RepoVehiculos", "createVehiculo errorBody: $err")
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Vehiculo>, t: Throwable) {
                android.util.Log.e("RepoVehiculos", "createVehiculo failure", t)
                cb(Result.failure(t))
            }
        })
    }

}