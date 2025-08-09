package com.pucetec.timeformed.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.domain.TreatmentMed
import com.pucetec.timeformed.repository.MedRepository
import com.pucetec.timeformed.repository.TreatmentMedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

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
                Log.d("TreatmentMedVM", "📥 Tratamiento $treatmentId cargado con ${list.size} meds.")
                _treatmentMeds.value = list
            } catch (e: Exception) {
                Log.e("TreatmentMedVM", "❌ Error al cargar meds por tratamiento: ${e.message}", e)
            }
        }
    }

    fun loadAllMeds() {
        viewModelScope.launch {
            try {
                val list = medRepository.getAll()
                Log.d("TreatmentMedVM", "📦 Medicamentos cargados: ${list.size}")
                list.forEach { Log.d("TreatmentMedVM", "🔹 ${it.id} - ${it.name}") }
                _meds.value = list
            } catch (e: Exception) {
                Log.e("TreatmentMedVM", "❌ Error al cargar todos los medicamentos: ${e.message}", e)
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
        refreshAfterCreate: Boolean = true, // activa refresco desde server si ya tienes el endpoint
        onSuccess: () -> Unit = {}
    ) {
        val fixedHour = if (Regex("""^\d{2}:\d{2}$""").matches(startHour)) "$startHour:00" else startHour

        val newItem = TreatmentMed(
            id = 0L,
            treatmentId = treatmentId,
            medId = medId,
            medName = "",
            dose = dose,
            frequencyHours = frequencyHours,
            durationDays = durationDays,
            startHour = fixedHour
        )

        Log.d("TreatmentMedVM", "📝 Creando TM: tId=$treatmentId, medId=$medId, dose=$dose, freq=$frequencyHours, days=$durationDays, hour=$fixedHour")

        viewModelScope.launch {
            try {
                val created = treatmentMedRepository.create(newItem)
                // optimistic update
                _treatmentMeds.value = _treatmentMeds.value + created
                Log.d("TreatmentMedVM", "✅ Creado TM id=${created.id} med=${created.medName}")

                if (refreshAfterCreate) {
                    try {
                        val serverList = treatmentMedRepository.getByTreatmentId(treatmentId)
                        _treatmentMeds.value = serverList
                        Log.d("TreatmentMedVM", "🔄 Refrescado desde server: ${serverList.size}")
                    } catch (e: Exception) {
                        Log.w("TreatmentMedVM", "⚠️ No se pudo refrescar: ${e.message}")
                    }
                }

                onSuccess()
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()
                Log.e("TreatmentMedVM", "❌ HTTP ${e.code()} al crear TM. Body=$body", e)
            } catch (e: Exception) {
                Log.e("TreatmentMedVM", "❌ Error creando TM: ${e.message}", e)
            }
        }
    }

    fun delete(id: Long, treatmentId: Long) {
        viewModelScope.launch {
            try {
                treatmentMedRepository.delete(id)
                loadByTreatmentId(treatmentId)
            } catch (e: Exception) {
                Log.e("TreatmentMedVM", "❌ Error al eliminar TreatmentMed: ${e.message}", e)
            }
        }
    }
}