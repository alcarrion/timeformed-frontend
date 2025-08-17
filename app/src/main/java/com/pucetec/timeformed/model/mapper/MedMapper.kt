package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.dto.MedRequest
import com.pucetec.timeformed.model.dto.MedResponse

// De Response (del backend) a Domain (para tu app)
fun MedResponse.toDomain() = Med(
    id = id,
    name = name,
    description = description,
    userId = userId
)

// De Domain (tu app) a Request (para enviar al backend)
fun Med.toRequest() = MedRequest(
    name = name,
    description = description,
    userId = userId
)
