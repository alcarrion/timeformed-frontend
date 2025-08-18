package com.pucetec.timeformed.model.domain

import java.time.LocalDateTime

data class Take(
    val id: Long = 0,
    val treatmentMedId: Long,
    val scheduledDateTime: LocalDateTime,
    val takenDateTime: LocalDateTime? = null,
    val wasTaken: Boolean = false,
    val medicamentName: String = "",
    val dose: String = ""
)