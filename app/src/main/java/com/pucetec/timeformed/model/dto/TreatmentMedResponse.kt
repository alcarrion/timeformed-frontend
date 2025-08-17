package com.pucetec.timeformed.model.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TreatmentMedResponse(
    val id: Long,

    @Json(name = "treatment_id")
    val treatmentId: Long,

    @Json(name = "med")
    val med: MedResponse,

    @Json(name = "dose")
    val dose: String,

    @Json(name = "frequency_hours")
    val frequencyHours: Int,

    @Json(name = "duration_days")
    val durationDays: Int,

    @Json(name = "start_hour")
    val startHour: String
)
