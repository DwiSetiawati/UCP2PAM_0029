package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.ServiceApiAuth
import com.example.ternakku.apiservice.ServiceApiHewan
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    // 10.0.2.2 = alamat localhost komputer jika diakses dari emulator Android
    // Ganti dengan IP laptop (mis. http://192.168.1.5:3000/api/v1/) jika memakai HP fisik
    private val baseurl = "http://10.0.2.2:3000/api/v1/"

    override val sessionManager: SessionManager = SessionManager(context)

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(
            JsonConfig.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    private val serviceApiHewan: ServiceApiHewan by lazy {
        retrofit.create(ServiceApiHewan::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth, sessionManager)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(serviceApiHewan)
    }
}

// Konfigurasi JSON dipakai bersama oleh Retrofit dan parser pesan error
val JsonConfig = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    isLenient = true
    coerceInputValues = true
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}
