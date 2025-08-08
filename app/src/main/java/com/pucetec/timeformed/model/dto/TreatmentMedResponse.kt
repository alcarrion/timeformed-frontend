package com.pucetec.timeformed.model.dto

data class TreatmentMedResponse(
    val id: Long,
    val med: MedResponse,
    val dose: String,
    val frequencyHours: Int,
    val durationDays: Int,
    val startHour: String
)