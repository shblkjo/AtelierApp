package ru.mypackege.atelierapp.data.remote

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

import ru.mypackege.atelierapp.data.model.auth.ProfileResponse
import ru.mypackege.atelierapp.data.model.auth.ProfileUpdateRequest
import ru.mypackege.atelierapp.data.model.auth.ChangePasswordRequest

interface ProfileApi {

    @GET("api/users/me")
    fun getProfile(
        @Header("Authorization") token: String
    ): Call<ProfileResponse>

    @PUT("api/users/me")
    fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: ProfileUpdateRequest
    ): Call<ProfileResponse>

    @PUT("api/users/me/password")
    fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Call<MessageResponse>
}