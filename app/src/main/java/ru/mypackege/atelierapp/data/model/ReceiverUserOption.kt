package ru.mypackege.atelierapp.data.model

data class ReceiverUserOption(
    val id: Long,
    val fullName: String
) {
    override fun toString(): String = fullName
}
