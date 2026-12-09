package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Representasi tabel User (model Sequelize "Account") pada backend
@Serializable
data class DataUser(
    val id: String = "",
    val username: String = "",
    val email: String? = null
)
