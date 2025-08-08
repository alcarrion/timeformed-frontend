package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.model.dto.TreatmentMedRequest
import com.pucetec.timeformed.model.dto.TreatmentMedResponse

fun TreatmentMed.toRequest() = TreatmentMedRequest(
    treatmentId = treatmentId,
    medId = medId,
    dose = dose,
    frequencyHours = frequencyHours,
    durationDays = durationDays,
    startHour = startHour
)

fun TreatmentMedResponse.toDomain() = TreatmentMed(
    id = id,
    treatmentId = med.id, // esto puede variar si el back no devuelve treatment
    medId = med.id,
    medName = med.name,
    dose = dose,
    frequencyHours = frequencyHours,
    durationDays = durationDays,
    startHour = startHour
)
