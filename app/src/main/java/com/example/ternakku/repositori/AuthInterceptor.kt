package com.example.ternakku.repositori

import okhttp3.Interceptor
import okhttp3.Response

/*
 * Menyisipkan header "Authorization: Bearer <token>" pada setiap request.
 * Jika server membalas 401/403 (token tidak ada / tidak valid / kadaluarsa)
 * pada endpoint yang dilindungi, sesi dihapus sehingga user diarahkan ke Login.
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.getToken()
        val request = chain.request()

        val requestBaru = if (token != null) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        val response = chain.proceed(requestBaru)

        val isEndpointAuth = request.url.encodedPath.contains("/auth/")
        if (!isEndpointAuth && (response.code == 401 || response.code == 403)) {
            sessionManager.hapusSesi()
        }
        return response
    }
}
