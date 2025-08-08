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

    fun loadByTreatmentId(treatmentId: Long) {
        viewModelScope.launch {
            try {
                val list = treatmentMedRepository.getByTreatmentId(treatmentId)
                println("📥 Tratamiento cargado con ${list.size} medicamentos.")
                _treatmentMeds.value = list
            } catch (e: Exception) {
                println("❌ Error al cargar medicamentos por tratamiento: ${e.message}")
            }
        }
    }

    fun loadAllMeds() {
        viewModelScope.launch {
            try {
                val list = medRepository.getAll()
                println("📦 Medicamentos cargados: ${list.size}")
                list.forEach { println("🔹 ${it.name}") }
                _meds.value = list
            } catch (e: Exception) {
                println("❌ Error al cargar todos los medicamentos: ${e.message}")
            }
        }
    }

    fun create(treatmentMed: TreatmentMed, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                treatmentMedRepository.create(treatmentMed)
                loadByTreatmentId(treatmentMed.treatmentId)
                onSuccess()
            } catch (e: Exception) {
                println("❌ Error al crear TreatmentMed: ${e.message}")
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
        val treatmentMed = TreatmentMed(
            id = null,
            treatmentId = treatmentId,
            medId = medId,
            medName = "", // backend lo completa
            dose = dose,
            frequencyHours = frequencyHours,
            durationDays = durationDays,
            startHour = startHour
        )
        create(treatmentMed, onSuccess)
    }

    fun delete(id: Long, treatmentId: Long) {
        viewModelScope.launch {
            try {
                treatmentMedRepository.delete(id)
                loadByTreatmentId(treatmentId)
            } catch (e: Exception) {
                println("❌ Error al eliminar TreatmentMed: ${e.message}")
            }
        }
    }
}
