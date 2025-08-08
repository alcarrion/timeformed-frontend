package com.pucetec.timeformed.model.domain

data class Treatment(
    val id: Long = 0, // ← importante: igual que en el backend
    val name: String,
    val description: String,
    val userId: Long
)
