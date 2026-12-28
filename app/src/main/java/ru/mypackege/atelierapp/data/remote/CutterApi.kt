
package ru.mypackege.atelierapp.data.remote

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import ru.mypackege.atelierapp.data.model.CutterOrder
import ru.mypackege.atelierapp.data.model.CutterStatus
import ru.mypackege.atelierapp.data.model.OrderPassport

interface CutterApi {

    // Список заказов текущего закройщика
    @GET("api/cutter/orders")
    fun getOrders(
        @Header("Authorization") token: String
    ): Call<List<CutterOrder>>

    // Информация о заказе
    @GET("api/cutter/orders/{orderId}")
    fun getOrder(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: Long
    ): Call<CutterOrder>

    // Получение паспорта заказа
    @GET("api/cutter/orders/{orderId}/passport")
    fun getPassport(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: Long
    ): Call<OrderPassport>

    // Создание или редактирование паспорта
    @PUT("api/cutter/orders/{orderId}/passport")
    fun savePassport(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: Long,
        @Body passport: OrderPassport
    ): Call<OrderPassport>

    // Загрузка двух технических рисунков
    @Multipart
    @PUT("api/cutter/orders/{orderId}/passport/drawings")
    fun uploadDrawings(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: Long,
        @Part drawing1: MultipartBody.Part,
        @Part drawing2: MultipartBody.Part
    ): Call<OrderPassport>

    // Изменение статуса заказа
    @PATCH("api/cutter/orders/{orderId}/status")
    fun updateStatus(
        @Header("Authorization") token: String,
        @Path("orderId") orderId: Long,
        @Body status: CutterStatus
    ): Call<CutterOrder>
}
