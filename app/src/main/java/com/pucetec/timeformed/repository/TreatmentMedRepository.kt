package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.model.mapper.toRequest
import com.pucetec.timeformed.network.ApiClient

class TreatmentMedRepository {
    private val api = ApiClient.apiService

    suspend fun getByTreatmentId(treatmentId: Long): List<TreatmentMed> =
        api.getTreatmentMedsByTreatmentId(treatmentId).map { it.toDomain(treatmentId) }

    suspend fun create(treatmentMed: TreatmentMed): TreatmentMed =
        api.createTreatmentMed(treatmentMed.toRequest()).toDomain(treatmentMed.treatmentId)

    suspend fun delete(id: Long) = api.deleteTreatmentMed(id)
}