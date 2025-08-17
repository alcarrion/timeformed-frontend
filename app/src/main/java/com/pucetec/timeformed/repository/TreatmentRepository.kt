package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.Treatment
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.model.mapper.toRequest
import com.pucetec.timeformed.network.ApiClient

class TreatmentRepository {

    private val api = ApiClient.apiService

    // 🔵 Trae todos y filtra en el front por usuario
    suspend fun listByUser(userId: Long): List<Treatment> =
        api.getAllTreatments()
            .map { it.toDomain() }
            .filter { it.userId == userId }

    suspend fun getAll(): List<Treatment> =
        api.getAllTreatments().map { it.toDomain() }

    suspend fun create(treatment: Treatment): Treatment =
        api.createTreatment(treatment.toRequest()).toDomain()

    suspend fun update(treatment: Treatment): Treatment {
        require(treatment.id > 0) { "No se puede actualizar un tratamiento sin ID" }
        return api.updateTreatment(treatment.id, treatment.toRequest()).toDomain()
    }

    suspend fun delete(id: Long) {
        require(id > 0) { "No se puede eliminar un tratamiento sin ID" }
        api.deleteTreatment(id)
    }
}
