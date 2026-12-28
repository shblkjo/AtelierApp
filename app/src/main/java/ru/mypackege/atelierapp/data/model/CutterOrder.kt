package ru.mypackege.atelierapp.data.model

data class CutterOrder(
    val id: Long = 0,
    val orderNumber: String = "",
    val customerName: String? = null,
    val serviceName: String? = null,
    val catalogItemTitle: String? = null,
    val createdAt: String? = null,
    val readyDate: String? = null,
    val totalPrice: Double = 0.0,
    val notes: String? = null,
    val status: String = "NEW"
)
