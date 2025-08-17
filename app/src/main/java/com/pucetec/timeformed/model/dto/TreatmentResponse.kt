package com.pucetec.timeformed.model.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TreatmentResponse(
    val id: Long,
    val name: String,
    val description: String,
    @Json(name = "user_id") val userId: Long
)
