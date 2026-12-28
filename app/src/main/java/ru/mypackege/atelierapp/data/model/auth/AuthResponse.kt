package ru.mypackege.atelierapp.data.model.auth

data class AuthResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val role: String,
    val firstName: String,
    val lastName: String
)