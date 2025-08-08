package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Treatment
import com.pucetec.timeformed.model.dto.TreatmentRequest
import com.pucetec.timeformed.model.dto.TreatmentResponse

fun Treatment.toRequest(): TreatmentRequest =
    TreatmentRequest(
        name = this.name,
        description = this.description,
        userId = this.userId
    )

fun TreatmentResponse.toDomain(): Treatment =
    Treatment(
        id = this.id,
        name = this.name,
        description = this.description,
        userId = this.userId
    )
