package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Representasi tabel Katalog (model Sequelize "Hewan") pada backend
@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// Body request untuk tambah / edit hewan (tanpa id & timestamp)
@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)
