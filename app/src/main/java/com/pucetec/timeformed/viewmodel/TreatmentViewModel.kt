package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Treatment
import com.pucetec.timeformed.repository.TreatmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TreatmentViewModel : ViewModel() {

    private val repository = TreatmentRepository()

    private val _treatments = MutableStateFlow<List<Treatment>>(emptyList())
    val treatments: StateFlow<List<Treatment>> = _treatments

    fun loadTreatmentsForUser(userId: Long) {
        viewModelScope.launch {
            try {
                val all = repository.getAll()
                _treatments.value = all.filter { it.userId == userId }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun createTreatment(treatment: Treatment, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.create(treatment)
                loadTreatmentsForUser(treatment.userId)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteTreatment(id: Long, userId: Long) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                loadTreatmentsForUser(userId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
