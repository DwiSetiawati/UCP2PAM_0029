package com.example.ternakku.repositori

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Menyimpan token JWT & username secara lokal (SharedPreferences)
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val _token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))
    val token: StateFlow<String?> = _token.asStateFlow()

    fun getToken(): String? = _token.value

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""

    fun simpanSesi(token: String, username: String) {
        prefs.edit {
            putString(KEY_TOKEN, token)
            putString(KEY_USERNAME, username)
        }
        _token.value = token
    }

    fun hapusSesi() {
        prefs.edit { clear() }
        _token.value = null
    }

    companion object {
        private const val PREF_NAME = "ternakku_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_USERNAME = "username"
    }
}
