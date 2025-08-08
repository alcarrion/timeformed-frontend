package com.pucetec.timeformed.model.domain


data class TreatmentMed(
    val id: Long? = null,
    val treatmentId: Long,
    val medId: Long,
    val medName: String = "",
    val dose: String,
    val frequencyHours: Int,
    val durationDays: Int,
    val startHour: String
)