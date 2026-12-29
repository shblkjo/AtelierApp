package ru.mypackege.atelierapp

/**
 * Преобразует технический статус заказа
 * в название, отображаемое пользователю.
 */
fun getStatusName(status: String): String {
    return when (status) {
        "NEW" -> "Новый"
        "IN_PROGRESS" -> "В работе"
        "FITTING" -> "Примерка"
        "READY" -> "Готов"
        "ISSUED" -> "Выдан"
        "CANCELLED" -> "Отменён"
        else -> status
    }
}