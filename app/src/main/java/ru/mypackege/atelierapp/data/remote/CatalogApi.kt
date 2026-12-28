package ru.mypackege.atelierapp.data.remote

import retrofit2.Call
import retrofit2.http.GET
import ru.mypackege.atelierapp.data.model.CatalogItem

interface CatalogApi {

    @GET("api/catalog")
    fun getCatalog(): Call<List<CatalogItem>>
}