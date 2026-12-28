package ru.mypackege.atelierapp.data.remote

import ru.mypackege.atelierapp.data.model.auth.AuthResponse
import ru.mypackege.atelierapp.data.model.auth.LoginRequest
import ru.mypackege.atelierapp.data.model.auth.RegisterRequest

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

data class MessageResponse(
    val message: String
)

interface AuthApi {

    @POST("api/auth/send-code")
    fun sendCode(
        @Query("email") email: String
    ): Call<MessageResponse>

    @POST("api/auth/register")
    fun register(
        @Body request: RegisterRequest
    ): Call<AuthResponse>

    @POST("api/auth/login")
    fun login(
        @Body request: LoginRequest
    ): Call<AuthResponse>
}