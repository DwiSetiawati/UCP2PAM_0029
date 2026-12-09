package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiHewan
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.ResponseApi

interface RepositoryHewan {
    suspend fun getDataHewan(search: String? = null, status: String? = null): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(requestHewan: RequestHewan): ResponseApi<DataHewan>
    suspend fun editSatuHewan(id: Int, requestHewan: RequestHewan): ResponseApi<DataHewan>
    suspend fun hapusSatuHewan(id: Int): ResponseApi<DataHewan>
}

