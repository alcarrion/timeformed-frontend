package com.pucetec.timeformed.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.notification.NotificationHelper
import com.pucetec.timeformed.repository.MedRepository
import com.pucetec.timeformed.repository.TakeRepository
import com.pucetec.timeformed.repository.TreatmentMedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class TreatmentMedViewModel(
    private val context: Context // 🔔 AGREGADO CONTEXT
) : ViewModel() {
    private val treatmentMedRepository = TreatmentMedRepository()
    private val medRepository = MedRepository()
    private val takeRepository = TakeRepository()

    // 🔔 HELPER PARA NOTIFICACIONES
    private val notificationHelper = NotificationHelper(context)

    private val _treatmentMeds = MutableStateFlow<List<TreatmentMed>>(emptyList())
    val treatmentMeds: StateFlow<List<TreatmentMed>> = _treatmentMeds

    private val _meds = MutableStateFlow<List<Med>>(emptyList())
    val meds: StateFlow<List<Med>> = _meds

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _treatmentId = MutableStateFlow<Long?>(null)

    // ✅ NUEVO: Estado para mostrar progreso de creación de Takes
    private val _creatingTakes = MutableStateFlow(false)
    val creatingTakes: StateFlow<Boolean> = _creatingTakes

    private val _takesCreated = MutableStateFlow<Int>(0)
    val takesCreated: StateFlow<Int> = _takesCreated

    fun setTreatmentId(treatmentId: Long) {
        _treatmentId.value = treatmentId
    }

    fun loadTreatmentMeds(treatmentId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = treatmentMedRepository.getByTreatmentId(treatmentId)
                _treatmentMeds.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Error cargando medicamentos del tratamiento"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMedsByUser(userId: Long) {
        viewModelScope.launch {
            try {
                val result = medRepository.listByUser(userId)
                _meds.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Error cargando medicamentos del usuario"
            }
        }
    }

    fun createTreatmentMed(
        treatmentId: Long,
        medId: Long,
        dose: String,
        frequencyHours: Int,
        durationDays: Int,
        startHour: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _takesCreated.value = 0

            try {
                val treatmentMed = TreatmentMed(
                    treatmentId = treatmentId,
                    medId = medId,
                    dose = dose,
                    frequencyHours = frequencyHours,
                    durationDays = durationDays,
                    startHour = startHour
                )

                // 1. Crear TreatmentMed
                val createdTreatmentMed = treatmentMedRepository.create(treatmentMed)

                // 2. ✅ CREAR TAKES AUTOMÁTICAMENTE CON NOTIFICACIONES
                createAutomaticTakes(
                    treatmentMedId = createdTreatmentMed.id,
                    frequencyHours = frequencyHours,
                    durationDays = durationDays,
                    startHour = startHour,
                    dose = dose // 🔔 PASAMOS LA DOSIS
                )

                loadTreatmentMeds(treatmentId)
                onSuccess()

            } catch (e: Exception) {
                _error.value = e.message ?: "Error creando medicamento del tratamiento"
            } finally {
                _isLoading.value = false
                _creatingTakes.value = false
            }
        }
    }

    // ✅ FUNCIÓN ACTUALIZADA: Crear Takes automáticamente CON NOTIFICACIONES
    private suspend fun createAutomaticTakes(
        treatmentMedId: Long,
        frequencyHours: Int,
        durationDays: Int,
        startHour: String,
        dose: String // 🔔 AGREGADO PARÁMETRO DOSE
    ) {
        _creatingTakes.value = true

        try {
            // Parsear la hora de inicio (ej: "08:00" → LocalTime)
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val startTime = LocalTime.parse(startHour, timeFormatter)

            // Fecha y hora de inicio (hoy a la hora especificada)
            var currentDateTime = LocalDateTime.now()
                .withHour(startTime.hour)
                .withMinute(startTime.minute)
                .withSecond(0)
                .withNano(0)

            // Si la hora ya pasó hoy, empezar mañana
            if (currentDateTime.isBefore(LocalDateTime.now())) {
                currentDateTime = currentDateTime.plusDays(1)
            }

            // Calcular total de tomas: (24 horas / frecuencia) * días
            val takesPerDay = 24 / frequencyHours
            val totalTakes = takesPerDay * durationDays

            // Crear cada Take
            repeat(totalTakes) { index ->
                val take = Take(
                    treatmentMedId = treatmentMedId,
                    scheduledDateTime = currentDateTime,
                    takenDateTime = null,
                    wasTaken = false
                )

                // 1. Crear take en backend
                val createdTake = takeRepository.create(take)

                // 🔔 2. PROGRAMAR NOTIFICACIÓN PARA ESTA TOMA
                notificationHelper.scheduleNotification(
                    takeId = createdTake.id,
                    medicationName = "Medicamento", // Por ahora hardcodeado
                    dose = dose,
                    scheduledDateTime = currentDateTime
                )

                // Actualizar progreso
                _takesCreated.value = index + 1

                // Avanzar a la siguiente toma
                currentDateTime = currentDateTime.plusHours(frequencyHours.toLong())
            }

            println("✅ Creadas $totalTakes tomas automáticas con notificaciones")

        } catch (e: Exception) {
            // Log del error pero no fallar todo el proceso
            println("Error creando takes automáticas: ${e.message}")
            _error.value = "Advertencia: Algunas tomas no se pudieron programar automáticamente"
        }
    }

    fun updateTreatmentMed(treatmentMed: TreatmentMed, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                treatmentMedRepository.update(treatmentMed)
                loadTreatmentMeds(treatmentMed.treatmentId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error actualizando medicamento del tratamiento"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteTreatmentMed(id: Long, treatmentId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                treatmentMedRepository.delete(id)
                loadTreatmentMeds(treatmentId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Error eliminando medicamento del tratamiento"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}