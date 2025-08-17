package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Treatment
import com.pucetec.timeformed.model.dto.TreatmentRequest
import com.pucetec.timeformed.model.dto.TreatmentResponse

fun Treatment.toRequest(): TreatmentRequest =
    TreatmentRequest(
        name = name,
        description = description,
        userId = userId
    )

fun TreatmentResponse.toDomain(): Treatment =
    Treatment(
        id = id,
        name = name,
        description = description,
        userId = userId
    )
