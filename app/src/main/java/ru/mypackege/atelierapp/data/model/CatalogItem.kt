package ru.mypackege.atelierapp.data.model

import com.google.gson.annotations.SerializedName

data class CatalogItem(
    val id: Long,
    val itemTypeId: Long,
    val title: String,
    val description: String?,
    val style: String?,
    val silhouette: String?,
    val color: String?,
    val season: String?,
    val basePrice: Double,
    val imageUrl: String?,
    @SerializedName("archived")
    val isArchived: Boolean,
    val createdAt: String
)