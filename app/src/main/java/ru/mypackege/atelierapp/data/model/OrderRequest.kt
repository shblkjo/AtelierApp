package ru.mypackege.atelierapp.data.model

data class OrderRequest(
    val id: Long,
    val customerId: Long,
    val serviceId: Long?,
    val catalogItemId: Long?,
    val wishes: String?,
    val estimatedPrice: Double?,
    val status: String,
    val createdAt: String
)