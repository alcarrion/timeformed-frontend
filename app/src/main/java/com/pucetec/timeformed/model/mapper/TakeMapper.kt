package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.model.dto.TakeRequest
import com.pucetec.timeformed.model.dto.TakeResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TakeMapper {
    // Formatter para convertir LocalDateTime ↔ String
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

    fun toRequest(take: Take): TakeRequest = TakeRequest(
        treatmentMedId = take.treatmentMedId,
        scheduledDateTime = take.scheduledDateTime.format(formatter),
        takenDateTime = take.takenDateTime?.format(formatter),
        wasTaken = take.wasTaken
    )

    fun toDomain(response: TakeResponse): Take = Take(
        id = response.id,
        treatmentMedId = response.treatmentMedId,
        scheduledDateTime = LocalDateTime.parse(response.scheduledDateTime, formatter),
        takenDateTime = response.takenDateTime?.let { LocalDateTime.parse(it, formatter) },
        wasTaken = response.wasTaken,
        // AGREGAR ESTOS DOS CAMPOS:
        medicamentName = response.medicamentName,
        dose = response.dose
    )

    fun toDomainList(responses: List<TakeResponse>): List<Take> =
        responses.map { toDomain(it) }
}