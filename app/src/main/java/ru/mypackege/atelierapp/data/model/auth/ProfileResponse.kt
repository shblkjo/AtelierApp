package ru.mypackege.atelierapp.data.model.auth

data class ProfileResponse(
    val id: Long,
    val username: String,
    val role: String,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val email: String?,
    val phone: String?
)