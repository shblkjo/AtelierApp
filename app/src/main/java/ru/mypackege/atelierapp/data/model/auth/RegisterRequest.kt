package ru.mypackege.atelierapp.data.model.auth

data class RegisterRequest(
    val username: String,
    val password: String,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val email: String,
    val phone: String?,
    val verificationCode: String
)