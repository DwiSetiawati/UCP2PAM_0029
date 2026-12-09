package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException

class EntryViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = uiStateHewan.copy(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan),
            pesanError = null
        )
    }

    fun clearError() {
        uiStateHewan = uiStateHewan.copy(pesanError = null)
    }

    /* Fungsi untuk menyimpan data yang di-entry, return true jika berhasil */
    suspend fun addHewan(): Boolean {
        if (!validasiInput(uiStateHewan.detailHewan) || uiStateHewan.isLoading) return false

        uiStateHewan = uiStateHewan.copy(isLoading = true, pesanError = null)
        return try {
            repositoryHewan.postDataHewan(uiStateHewan.detailHewan.toRequestHewan())
            uiStateHewan = uiStateHewan.copy(isLoading = false)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            uiStateHewan = uiStateHewan.copy(isLoading = false, pesanError = e.toPesanError())
            false
        }
    }
}

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    val pesanError: String? = null
)

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = STATUS_TERSEDIA
)

const val STATUS_TERSEDIA = "tersedia"
const val STATUS_TERJUAL = "terjual"

/* Fungsi untuk memvalidasi input (sama dengan aturan validasi di backend) */
fun validasiInput(detailHewan: DetailHewan): Boolean = with(detailHewan) {
    val nilaiHarga = harga.toLongOrNull()
    nama.isNotBlank() &&
            jenis.isNotBlank() &&
            nilaiHarga != null && nilaiHarga > 0 && nilaiHarga <= Int.MAX_VALUE &&
            status in listOf(STATUS_TERSEDIA, STATUS_TERJUAL)
}

fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toUiStateHewan(
    isEntryValid: Boolean = false
): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga.toString(),
    status = status
)
