package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.repository.TreatmentMedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TreatmentMedViewModel : ViewModel() {

    private val repository = TreatmentMedRepository()

    private val _treatmentMeds = MutableStateFlow<List<TreatmentMed>>(emptyList())
    val treatmentMeds: StateFlow<List<TreatmentMed>> = _treatmentMeds

    // 🔵 Cargar medicamentos por tratamiento
    fun loadByTreatmentId(treatmentId: Long) {
        viewModelScope.launch {
            try {
                val list = repository.getByTreatmentId(treatmentId)
                _treatmentMeds.value = list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 🟢 Crear usando objeto completo
    fun create(treatmentMed: TreatmentMed, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.create(treatmentMed)
                loadByTreatmentId(treatmentMed.treatmentId)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 🟣 Crear usando campos separados (más fácil para la UI)
    fun createTreatmentMed(
        treatmentId: Long,
        medId: Long,
        dose: String,
        frequencyHours: Int,
        durationDays: Int,
        startHour: String,
        onSuccess: () -> Unit = {}
    ) {
        val treatmentMed = TreatmentMed(
            id = null,
            treatmentId = treatmentId,
            medId = medId,
            medName = "", // El backend lo completará
            dose = dose,
            frequencyHours = frequencyHours,
            durationDays = durationDays,
            startHour = startHour
        )

        create(treatmentMed, onSuccess)
    }

    // 🔴 Eliminar por ID
    fun delete(id: Long, treatmentId: Long) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                loadByTreatmentId(treatmentId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
