// =====================================
// ARCHIVO: TakeMapper.kt (ACTUALIZADO)
// =====================================
package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.model.dto.TakeRequest
import com.pucetec.timeformed.model.dto.TakeResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Formatter para convertir LocalDateTime ↔ String
private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

fun Take.toRequest() = TakeRequest(
    treatmentMedId = treatmentMedId,
    scheduledDateTime = scheduledDateTime.format(formatter), // LocalDateTime → String
    takenDateTime = takenDateTime?.format(formatter),        // LocalDateTime → String
    wasTaken = wasTaken
)

fun TakeResponse.toDomain(treatmentMedId: Long) = Take(
    id = id,
    treatmentMedId = treatmentMedId,
    scheduledDateTime = LocalDateTime.parse(scheduledDateTime, formatter), // String → LocalDateTime
    takenDateTime = takenDateTime?.let { LocalDateTime.parse(it, formatter) }, // String → LocalDateTime
    wasTaken = wasTaken
)