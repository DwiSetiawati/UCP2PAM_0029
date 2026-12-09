package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiAuth
import com.example.ternakku.modeldata.DataUser
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseApi
import com.example.ternakku.modeldata.ResponseLogin
import kotlinx.coroutines.flow.StateFlow

interface RepositoryAuth {
    val token: StateFlow<String?>
    fun getUsername(): String
    suspend fun login(email: String, password: String): ResponseLogin
    suspend fun register(username: String, email: String, password: String): ResponseApi<DataUser>
    fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val sessionManager: SessionManager
) : RepositoryAuth {

    override val token: StateFlow<String?> = sessionManager.token

    override fun getUsername(): String = sessionManager.getUsername()

    // Authentication: kirim kredensial, simpan token JWT jika berhasil
    override suspend fun login(email: String, password: String): ResponseLogin {
        val response = serviceApiAuth.login(RequestLogin(email, password))
        sessionManager.simpanSesi(
            token = response.token,
            username = response.user?.username ?: email
        )
        return response
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): ResponseApi<DataUser> =
        serviceApiAuth.register(RequestRegister(username, email, password))

    override fun logout() = sessionManager.hapusSesi()
}
