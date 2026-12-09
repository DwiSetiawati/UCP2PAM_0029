package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Representasi tabel User (model Sequelize "Account") pada backend
@Serializable
data class DataUser(
    val id: String = "",
    val username: String = "",
    val email: String? = null
)

@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class ResponseLogin(
    val success: Boolean = true,
    val message: String = "",
    val token: String = "",
    val user: DataUser? = null
)
