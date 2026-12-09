package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.toPesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class DetailRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = ""
)

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isLoading: Boolean = false,
    val pesanError: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = uiStateRegister.copy(detailRegister = detailRegister, pesanError = null)
    }

    fun clearError() {
        uiStateRegister = uiStateRegister.copy(pesanError = null)
    }

    // Validasi sisi client, menyesuaikan aturan validasi di backend
    fun pesanValidasi(detail: DetailRegister = uiStateRegister.detailRegister): String? = with(detail) {
        when {
            username.isBlank() -> "Username wajib diisi"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.trim().contains(" ") -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            password != konfirmasiPassword -> "Konfirmasi password tidak sama"
            else -> null
        }
    }

    fun register() {
        val detail = uiStateRegister.detailRegister
        val error = pesanValidasi(detail)
        if (error != null) {
            uiStateRegister = uiStateRegister.copy(pesanError = error)
            return
        }
        if (uiStateRegister.isLoading) return

        viewModelScope.launch {
            uiStateRegister = uiStateRegister.copy(isLoading = true, pesanError = null)
            uiStateRegister = try {
                repositoryAuth.register(
                    username = detail.username.trim(),
                    email = detail.email.trim(),
                    password = detail.password
                )
                uiStateRegister.copy(isLoading = false, isSuccess = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiStateRegister.copy(isLoading = false, pesanError = e.toPesanError())
            }
        }
    }
}
