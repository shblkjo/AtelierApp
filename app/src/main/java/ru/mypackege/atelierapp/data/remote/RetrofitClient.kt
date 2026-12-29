package ru.mypackege.atelierapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Обеспечивает настройку Retrofit для взаимодействия
 * мобильного приложения с серверным REST API.
 */
object RetrofitClient {

    const val BASE_URL = "http://127.0.0.1:8080/"
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val catalogApi: CatalogApi by lazy {
        retrofit.create(CatalogApi::class.java)
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)

    }

    val profileApi: ProfileApi by lazy {
        retrofit.create(ProfileApi::class.java)
    }

    val clientApi: ClientApi by lazy {
        retrofit.create(ClientApi::class.java)
    }

    val receiverApi: ReceiverApi by lazy {
        retrofit.create(ReceiverApi::class.java)
    }

    val cutterApi: CutterApi by lazy {
        retrofit.create(CutterApi::class.java)
    }
}