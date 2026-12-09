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

class JaringanRepositoryHewan(
    private val serviceApiHewan: ServiceApiHewan
) : RepositoryHewan {

    override suspend fun getDataHewan(search: String?, status: String?): List<DataHewan> =
        serviceApiHewan.getHewan(
            search = search?.trim()?.takeIf { it.isNotEmpty() },
            status = status
        ).data.orEmpty()

    override suspend fun getSatuHewan(id: Int): DataHewan =
        serviceApiHewan.getSatuHewan(id).data
            ?: throw NoSuchElementException("Hewan tidak ditemukan")

    override suspend fun postDataHewan(requestHewan: RequestHewan): ResponseApi<DataHewan> =
        serviceApiHewan.postHewan(requestHewan)

    override suspend fun editSatuHewan(id: Int, requestHewan: RequestHewan): ResponseApi<DataHewan> =
        serviceApiHewan.editSatuHewan(id, requestHewan)

    override suspend fun hapusSatuHewan(id: Int): ResponseApi<DataHewan> =
        serviceApiHewan.hapusSatuHewan(id)
}
