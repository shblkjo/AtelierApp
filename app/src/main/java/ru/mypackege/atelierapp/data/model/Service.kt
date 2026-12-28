package ru.mypackege.atelierapp.data.model

import com.google.gson.annotations.SerializedName

data class Service(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Double,
    @SerializedName("active")
    val isActive: Boolean
)