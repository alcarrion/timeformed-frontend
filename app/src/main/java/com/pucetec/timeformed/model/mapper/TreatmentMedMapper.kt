package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.model.dto.TreatmentMedRequest
import com.pucetec.timeformed.model.dto.TreatmentMedResponse

// Domain → Request (para enviar al back)
fun TreatmentMed.toRequest() = TreatmentMedRequest(
    treatmentId = treatmentId,
    medId = medId,
    dose = dose,
    frequencyHours = frequencyHours,
    durationDays = durationDays,
    startHour = startHour
)

// Response → Domain (cuando recibes del back)
fun TreatmentMedResponse.toDomain(treatmentId: Long) = TreatmentMed(
    id = id,
    treatmentId = treatmentId, // este NO viene en el response, lo pasas desde fuera
    medId = med.id,
    medName = med.name,
    dose = dose,
    frequencyHours = frequencyHours,
    durationDays = durationDays,
    startHour = startHour
)
