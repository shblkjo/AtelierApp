
package ru.mypackege.atelierapp.data.model

data class Order(
    val id: Long,
    val orderNumber: String,
    val requestId: Long?,
    val customerId: Long,
    val receiverId: Long?,
    val cutterId: Long?,
    val createdAt: String,
    val readyDate: String?,
    val initialPrice: Double,
    val materialsCost: Double,
    val workCost: Double,
    val totalPrice: Double,
    val notes: String?,
    val status: OrderStatus,
    val itemTypeId: Long?,
    val catalogItemId: Long?,
    val serviceId: Long? = null,
    val customerName: String? = null,
    val cutterName: String? = null,
    val serviceName: String? = null,
    val catalogItemTitle: String? = null
)
