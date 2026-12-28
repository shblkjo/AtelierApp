package ru.mypackege.atelierapp.data.model.auth

data class ProfileUpdateRequest(
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val email: String?,
    val phone: String?
)