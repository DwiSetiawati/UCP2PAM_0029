package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan(isLoading = true))
        private set

    // true jika data awal gagal dimuat (form tidak bisa diedit)
    var gagalMemuat by mutableStateOf(false)
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        muatData()
    }

    fun muatData() {
        viewModelScope.launch {
            gagalMemuat = false
            uiStateHewan = uiStateHewan.copy(isLoading = true, pesanError = null)
            uiStateHewan = try {
                repositoryHewan.getSatuHewan(idHewan).toUiStateHewan(isEntryValid = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                gagalMemuat = true
                uiStateHewan.copy(isLoading = false, pesanError = e.toPesanError())
            }
        }
    }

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

    /* Return true jika data berhasil diupdate */
    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput(uiStateHewan.detailHewan) || uiStateHewan.isLoading) return false

        uiStateHewan = uiStateHewan.copy(isLoading = true, pesanError = null)
        return try {
            repositoryHewan.editSatuHewan(idHewan, uiStateHewan.detailHewan.toRequestHewan())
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
