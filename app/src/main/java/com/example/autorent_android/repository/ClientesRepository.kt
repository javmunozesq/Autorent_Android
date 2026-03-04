package com.example.autorent_android.repository

import com.example.autorent_android.model.Cliente
import com.example.autorent_android.model.ClienteCreate
import com.example.autorent_android.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClientesRepository {
    private val api = RetrofitClient.api

    fun fetchClientes(): Call<List<Cliente>> = api.getClientes()

    fun deleteCliente(id: Int): Call<Void> = api.deleteCliente(id)

    fun updateCliente(cliente: Cliente, cb: (Result<Cliente>) -> Unit) {
        api.updateCliente(cliente.id, cliente).enqueue(object : Callback<Cliente> {
            override fun onResponse(call: Call<Cliente>, response: Response<Cliente>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try { response.errorBody()?.string() ?: "Error ${response.code()}" } catch (e: Exception) { "Error ${response.code()}" }
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Cliente>, t: Throwable) {
                cb(Result.failure(t))
            }
        })
    }

    fun createCliente(clienteCreate: ClienteCreate, cb: (Result<Cliente>) -> Unit) {
        api.createCliente(clienteCreate).enqueue(object : Callback<Cliente> {
            override fun onResponse(call: Call<Cliente>, response: Response<Cliente>) {
                if (response.isSuccessful && response.body() != null) {
                    cb(Result.success(response.body()!!))
                } else {
                    val err = try { response.errorBody()?.string() ?: "Error ${response.code()}" } catch (e: Exception) { "Error ${response.code()}" }
                    cb(Result.failure(Exception(err)))
                }
            }
            override fun onFailure(call: Call<Cliente>, t: Throwable) {
                cb(Result.failure(t))
            }
        })
    }
}