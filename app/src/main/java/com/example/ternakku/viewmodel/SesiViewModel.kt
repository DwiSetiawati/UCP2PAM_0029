package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Memantau status login untuk mengatur navigasi (Login <-> Home)
class SesiViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean> = repositoryAuth.token
        .map { !it.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = !repositoryAuth.token.value.isNullOrBlank()
        )

    fun logout() = repositoryAuth.logout()
}
