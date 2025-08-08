package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.dto.MedResponse

fun MedResponse.toDomain(): Med = Med(
    id = this.id,
    name = this.name,
    description = this.description
)
