package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.model.mapper.toRequest
import com.pucetec.timeformed.network.ApiClient

class MedRepository {

    private val api = ApiClient.apiService

    // ✅ usa SIEMPRE este para listar solo las del usuario actual
    suspend fun listByUser(userId: Long): List<Med> =
        api.getMedsByUser(userId).map { it.toDomain() }


    suspend fun getById(id: Long): Med =
        api.getMedById(id).toDomain()

    suspend fun create(med: Med): Med =
        api.createMed(med.toRequest()).toDomain()

    suspend fun update(id: Long, med: Med): Med =
        api.updateMed(id, med.toRequest()).toDomain()

    suspend fun delete(id: Long) {
        api.deleteMed(id)
    }
}
