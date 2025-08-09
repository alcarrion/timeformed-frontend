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

fun TreatmentMedResponse.toDomain(treatmentId: Long) = TreatmentMed(
    id = id,
    treatmentId = treatmentId,
    medId = med.id,
    medName = med.name,
    dose = dose,
    frequencyHours = frequencyHours,
    durationDays = durationDays,
    startHour = startHour
)