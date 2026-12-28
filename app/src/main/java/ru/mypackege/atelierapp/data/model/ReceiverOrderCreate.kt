
package ru.mypackege.atelierapp.data.model

data class ReceiverOrderCreate(
    val requestId: Long? = null,
    val customerId: Long,
    val cutterId: Long,
    val serviceId: Long? = null,
    val catalogItemId: Long? = null,
    val itemTypeId: Long? = null,
    val readyDate: String? = null,
    val initialPrice: Double,
    val materialsCost: Double,
    val workCost: Double,
    val notes: String? = null
)
