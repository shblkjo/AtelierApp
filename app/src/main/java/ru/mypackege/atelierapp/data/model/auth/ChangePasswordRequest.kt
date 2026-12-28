package ru.mypackege.atelierapp.data.model.auth

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)