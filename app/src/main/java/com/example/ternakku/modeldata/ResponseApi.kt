package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Format response umum dari backend: { success, message, data }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

@Serializable
data class DetailError(
    val msg: String = "",
    val path: String? = null
)
