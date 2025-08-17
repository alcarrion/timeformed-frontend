package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.repository.MedRepository
import com.pucetec.timeformed.repository.TreatmentMedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TreatmentMedViewModel : ViewModel() {
    private val treatmentMedRepository = TreatmentMedRepository()
    private val medRepository = MedRepository()

    private val _treatmentMeds = MutableStateFlow<List<TreatmentMed>>(emptyList())
    val treatmentMeds: StateFlow<List<TreatmentMed>> = _treatmentMeds

    private val _meds = MutableStateFlow<List<Med>>(emptyList())
    val meds: StateFlow<List<Med>> = _meds

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _treatmentId = MutableStateFlow<Long?>(null)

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
            try {
                val treatmentMed = TreatmentMed(
                    treatmentId = treatmentId,
                    medId = medId,
                    dose = dose,
                    frequencyHours = frequencyHours,
                    durationDays = durationDays,
                    startHour = startHour
                )
                treatmentMedRepository.create(treatmentMed)
                loadTreatmentMeds(treatmentId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error creando medicamento del tratamiento"
            } finally {
                _isLoading.value = false
            }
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