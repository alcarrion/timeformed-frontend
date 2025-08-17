package com.pucetec.timeformed.model.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TreatmentMedRequest(
    @Json(name = "treatment_id")
    val treatmentId: Long,

    @Json(name = "med_id")
    val medId: Long,

    @Json(name = "dose")
    val dose: String,

    @Json(name = "frequency_hours")
    val frequencyHours: Int,

    @Json(name = "duration_days")
    val durationDays: Int,

    @Json(name = "start_hour")
    val startHour: String
)
