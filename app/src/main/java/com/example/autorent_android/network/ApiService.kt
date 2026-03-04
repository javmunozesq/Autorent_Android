package com.example.autorent_android.network

import com.example.autorent_android.model.Vehiculo
import com.example.autorent_android.model.Reserva
import com.example.autorent_android.model.Cliente
import com.example.autorent_android.model.ClienteCreate
import com.example.autorent_android.model.ReservaCreate
import com.example.autorent_android.model.VehiculoCreate
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // Vehículos
    @GET("vehiculos")
    fun getVehiculos(): Call<List<Vehiculo>>

    @DELETE("vehiculos/{id}")
    fun deleteVehiculo(@Path("id") id: Int): Call<Void>

    @PUT("vehiculos/{id}")
    fun updateVehiculo(@Path("id") id: Int, @Body vehiculo: Vehiculo): Call<Vehiculo>

    @POST("vehiculos")
    fun createVehiculo(@Body vehiculo: VehiculoCreate): Call<Vehiculo>

    // Reservas
    @GET("reservas")
    fun getReservas(): Call<List<Reserva>>

    @POST("reservas")
    fun createReserva(@Body reserva: ReservaCreate): Call<Reserva>

    @PUT("reservas/{id}")
    fun updateReserva(@Path("id") id: Int, @Body reserva: Reserva): Call<Reserva>

    @DELETE("reservas/{id}")
    fun deleteReserva(@Path("id") id: Int): Call<Void>


    // Clientes

    @GET("clientes")
    fun getClientes(): Call<List<Cliente>>

    @POST("clientes")
    fun createCliente(@Body cliente: ClienteCreate): Call<Cliente>

    @PUT("clientes/{id}")
    fun updateCliente(@Path("id") id: Int, @Body cliente: Cliente): Call<Cliente>

    @DELETE("clientes/{id}")
    fun deleteCliente(@Path("id") id: Int): Call<Void>


}