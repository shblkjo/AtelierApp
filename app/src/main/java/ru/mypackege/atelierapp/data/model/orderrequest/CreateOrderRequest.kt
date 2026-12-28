package ru.mypackege.atelierapp.data.model.orderrequest

data class CreateOrderRequest(
    val serviceId: Long? = null,
    val catalogItemId: Long? = null,
    val wishes: String? = null
)