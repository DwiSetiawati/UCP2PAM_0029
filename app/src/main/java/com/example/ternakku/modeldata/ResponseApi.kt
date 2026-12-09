package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Format response umum dari backend: { success, message, data }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

// Format response error dari backend: { success:false, message, errors:[{msg, path}] }
@Serializable
data class ResponseError(
    val success: Boolean = false,
    val message: String? = null,
    val errors: List<DetailError> = emptyList()
)

@Serializable
data class DetailError(
    val msg: String = "",
    val path: String? = null
)
