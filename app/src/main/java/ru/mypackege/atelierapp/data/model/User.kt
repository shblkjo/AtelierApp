package ru.mypackege.atelierapp.data.model

data class User(
    val id: Long,
    val username: String,
    val role: UserRole,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val email: String?,
    val phone: String?,
    val hireDate: String?,
    val isActive: Boolean,
    val createdAt: String
)