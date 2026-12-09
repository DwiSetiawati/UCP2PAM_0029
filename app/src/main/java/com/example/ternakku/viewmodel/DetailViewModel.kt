package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var isMenghapus by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    fun getSatuHewan() {
        viewModelScope.launch {
            if (statusUIDetail !is StatusUIDetail.Success) statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(satuHewan = repositoryHewan.getSatuHewan(idHewan))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUIDetail.Error(e.toPesanError())
            }
        }
    }

    fun clearError() {
        pesanError = null
    }

    /* Return true jika data berhasil dihapus */
    suspend fun hapusSatuHewan(): Boolean {
        isMenghapus = true
        return try {
            repositoryHewan.hapusSatuHewan(idHewan)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pesanError = e.toPesanError()
            false
        } finally {
            isMenghapus = false
        }
    }
}
