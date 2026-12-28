package ru.mypackege.atelierapp.data.remote

import ru.mypackege.atelierapp.data.model.Order
import ru.mypackege.atelierapp.data.model.Service
import ru.mypackege.atelierapp.data.model.orderrequest.CreateOrderRequest
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ClientApi {


    @GET("api/services")
    fun getServices(
        @Header("Authorization") token: String
    ): Call<List<Service>>

    @POST("api/order-requests")
    fun createRequest(
        @Header("Authorization") token: String,
        @Body request: CreateOrderRequest
    ): Call<ResponseBody>

    @GET("api/orders/my")
    fun getMyOrders(
        @Header("Authorization") token: String
    ): Call<List<Order>>
}