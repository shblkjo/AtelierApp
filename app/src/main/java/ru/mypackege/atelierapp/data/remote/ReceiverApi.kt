package ru.mypackege.atelierapp.data.remote

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import ru.mypackege.atelierapp.data.model.CatalogItem
import ru.mypackege.atelierapp.data.model.ItemType
import ru.mypackege.atelierapp.data.model.ReceiverOrderCreate
import ru.mypackege.atelierapp.data.model.ReceiverRequest
import ru.mypackege.atelierapp.data.model.ReceiverUserOption
import ru.mypackege.atelierapp.data.model.Service
import ru.mypackege.atelierapp.data.model.Order

interface ReceiverApi {

    @GET("api/receiver/requests")
    fun getRequests(
        @Header("Authorization") token: String
    ): Call<List<ReceiverRequest>>

    @GET("api/receiver/requests/{id}")
    fun getRequest(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Call<ReceiverRequest>

    @GET("api/receiver/clients")
    fun getClients(
        @Header("Authorization") token: String
    ): Call<List<ReceiverUserOption>>

    @GET("api/receiver/cutters")
    fun getCutters(
        @Header("Authorization") token: String
    ): Call<List<ReceiverUserOption>>

    @GET("api/receiver/item-types")
    fun getItemTypes(
        @Header("Authorization") token: String
    ): Call<List<ItemType>>

    @GET("api/catalog")
    fun getCatalog(
        @Header("Authorization") token: String
    ): Call<List<CatalogItem>>

    @GET("api/services")
    fun getServices(
        @Header("Authorization") token: String
    ): Call<List<Service>>

    @POST("api/receiver/orders")
    fun createOrder(
        @Header("Authorization") token: String,
        @Body order: ReceiverOrderCreate
    ): Call<ResponseBody>

    @GET("api/receiver/orders")
    fun getOrders(
        @Header("Authorization") token: String
    ): Call<List<Order>>

    @PATCH("api/receiver/orders/{id}/issue")
    fun issueOrder(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Call<ResponseBody>

}
