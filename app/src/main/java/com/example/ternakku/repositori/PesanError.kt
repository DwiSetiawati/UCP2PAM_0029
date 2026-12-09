package com.example.ternakku.repositori

import com.example.ternakku.modeldata.ResponseError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/*
 * Mengubah exception dari jaringan / server menjadi pesan yang mudah dipahami user.
 * Pesan dari backend (field "message") diprioritaskan.
 */
fun Throwable.toPesanError(): String = when (this) {
    is HttpException -> {
        val pesanServer = try {
            response()?.errorBody()?.string()?.let { body ->
                val error = JsonConfig.decodeFromString(ResponseError.serializer(), body)
                error.message ?: error.errors.firstOrNull()?.msg
            }
        } catch (e: Exception) {
            null
        }
        pesanServer ?: when (code()) {
            400 -> "Data yang dikirim tidak valid"
            401, 403 -> "Sesi berakhir, silakan login kembali"
            404 -> "Data tidak ditemukan"
            500 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan (kode ${code()})"
        }
    }
    is SocketTimeoutException -> "Server tidak merespon, coba lagi nanti"
    is IOException -> "Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi internet aktif"
    is SerializationException -> "Format data dari server tidak sesuai"
    else -> message ?: "Terjadi kesalahan yang tidak diketahui"
}
