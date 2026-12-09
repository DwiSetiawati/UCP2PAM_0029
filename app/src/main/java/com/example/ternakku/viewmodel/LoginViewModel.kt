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

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val pesanError: String? = null,
    val isSuccess: Boolean = false
) {
    val isEmailValid: Boolean
        get() = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    val isEntryValid: Boolean
        get() = isEmailValid && password.isNotBlank()
}

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    fun updateEmail(email: String) {
        uiStateLogin = uiStateLogin.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiStateLogin = uiStateLogin.copy(password = password, pesanError = null)
    }

    fun clearError() {
        uiStateLogin = uiStateLogin.copy(pesanError = null)
    }

    fun login() {
        if (!uiStateLogin.isEntryValid || uiStateLogin.isLoading) return

        viewModelScope.launch {
            uiStateLogin = uiStateLogin.copy(isLoading = true, pesanError = null)
            uiStateLogin = try {
                repositoryAuth.login(uiStateLogin.email.trim(), uiStateLogin.password)
                uiStateLogin.copy(isLoading = false, isSuccess = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiStateLogin.copy(isLoading = false, pesanError = e.toPesanError())
            }
        }
    }
}
