package ru.mypackege.atelierapp.data.model

data class ReceiverRequest(
    val id: Long,
    val customerId: Long,
    val customerName: String?,
    val serviceId: Long?,
    val serviceName: String?,
    val catalogItemId: Long?,
    val catalogItemTitle: String?,
    val wishes: String?,
    val estimatedPrice: Double?,
    val status: String,
    val createdAt: String?
)
