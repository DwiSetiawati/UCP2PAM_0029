package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.DataUser
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseApi
import com.example.ternakku.modeldata.ResponseLogin
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiAuth {
    @POST("auth/register")
    suspend fun register(@Body requestRegister: RequestRegister): ResponseApi<DataUser>

    @POST("auth/login")
    suspend fun login(@Body requestLogin: RequestLogin): ResponseLogin
}

// Semua endpoint hewan dilindungi JWT (header Authorization ditambahkan oleh AuthInterceptor)
interface ServiceApiHewan {
    @GET("hewan")
    suspend fun getHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): ResponseApi<List<DataHewan>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): ResponseApi<DataHewan>

    @POST("hewan")
    suspend fun postHewan(@Body requestHewan: RequestHewan): ResponseApi<DataHewan>

    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Path("id") id: Int,
        @Body requestHewan: RequestHewan
    ): ResponseApi<DataHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(@Path("id") id: Int): ResponseApi<DataHewan>
}

