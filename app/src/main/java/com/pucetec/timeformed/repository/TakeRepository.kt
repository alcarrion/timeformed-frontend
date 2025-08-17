package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.model.mapper.toDomain
import com.pucetec.timeformed.model.mapper.toRequest
import com.pucetec.timeformed.network.ApiClient
import java.time.LocalDate

class TakeRepository {
    private val api = ApiClient.apiService

    suspend fun getTakesByUser(userId: Long): List<Take> =
        api.getTakesByUser(userId).map { it.toDomain(0L) }

    suspend fun getTodayTakesByUser(userId: Long): List<Take> =
        getTakesByUser(userId).filter {
            it.scheduledDateTime.toLocalDate() == LocalDate.now()
        }

    suspend fun create(take: Take): Take =
        api.createTake(take.toRequest()).toDomain(take.treatmentMedId)

    suspend fun update(id: Long, take: Take): Take =
        api.updateTake(id, take.toRequest()).toDomain(take.treatmentMedId)

    suspend fun markAsTaken(takeId: Long, treatmentMedId: Long): Take {
        // Simplificado: solo cambiar el estado
        val updatedTake = Take(
            id = takeId,
            treatmentMedId = treatmentMedId,
            scheduledDateTime = java.time.LocalDateTime.now(),
            takenDateTime = java.time.LocalDateTime.now(),
            wasTaken = true
        )
        return update(takeId, updatedTake)
    }
}