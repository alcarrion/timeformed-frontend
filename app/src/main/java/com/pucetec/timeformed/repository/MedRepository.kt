package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.dto.MedRequest
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.network.ApiClient

class MedRepository {

    private val api = ApiClient.apiService

    suspend fun getAll(): List<Med> =
        api.getAllMeds().map { it.toDomain() }

    suspend fun getById(id: Long): Med =
        api.getMedById(id).toDomain()

    suspend fun create(request: MedRequest): Med =
        api.createMed(request).toDomain()

    suspend fun update(id: Long, request: MedRequest): Med =
        api.updateMed(id, request).toDomain()

    suspend fun delete(id: Long) {
        api.deleteMed(id)
    }
}
