package com.example.ternakku.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(
        val hewan: List<DataHewan> = listOf()
    ) : StatusUiHewan

    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    repositoryAuth: RepositoryAuth
) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // Search: kata kunci (nama / jenis) dan filter status
    var kataKunci by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    val username: String = repositoryAuth.getUsername()

    private var loadJob: Job? = null

    fun loadHewan() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { ambilData() }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(400) // debounce agar tidak request setiap ketikan
            ambilData()
        }
    }

    fun updateFilterStatus(status: String?) {
        filterStatus = status
        loadHewan()
    }

    private suspend fun ambilData() {
        if (listHewan !is StatusUiHewan.Success) listHewan = StatusUiHewan.Loading

        listHewan = try {
            StatusUiHewan.Success(
                hewan = repositoryHewan.getDataHewan(
                    search = kataKunci,
                    status = filterStatus
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("API_HEWAN", "Gagal mengambil data hewan", e)
            StatusUiHewan.Error(e.toPesanError())
        }
    }
}
