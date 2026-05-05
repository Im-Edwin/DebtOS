package com.debtos.family.data

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val accessToken: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val role: String
)

data class DebtUserBrief(
    val id: String,
    val fullName: String
)

data class DebtDto(
    val id: String,
    val title: String,
    val principal: Double,
    val dueDate: String,
    val status: String,
    val paid: Double,
    val remaining: Double,
    val user: DebtUserBrief
)
