package com.pucetec.timeformed.model.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TakeResponse(
    val id: Long,
    @Json(name = "scheduled_date_time") val scheduledDateTime: String,  // ✅ String
    @Json(name = "taken_date_time") val takenDateTime: String? = null,  // ✅ String
    @Json(name = "was_taken") val wasTaken: Boolean,
    @Json(name = "treatment_med_id") val treatmentMedId: Long,
    @Json(name = "medicament_name") val medicamentName: String,
    @Json(name = "dose") val dose: String
)