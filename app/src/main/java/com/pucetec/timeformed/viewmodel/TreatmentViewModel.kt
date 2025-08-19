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

    // Estados de la UI
    private val _treatments = MutableStateFlow<List<Treatment>>(emptyList())
    val treatments: StateFlow<List<Treatment>> = _treatments

    private val _selectedTreatment = MutableStateFlow<Treatment?>(null)
    val selectedTreatment: StateFlow<Treatment?> = _selectedTreatment

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Usuario actual (para no pasar siempre el userId)
    private val _userId = MutableStateFlow<Long?>(null)
    val userId: StateFlow<Long?> = _userId

    fun setUserId(id: Long) {
        _userId.value = id
        loadTreatmentsForUser(id)
    }

    // 🔵 Listar
    fun loadTreatmentsForUser(userId: Long? = _userId.value) {
        val uid = userId ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _treatments.value = repository.getAll().filter { it.userId == uid }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error cargando tratamientos"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟢 Crear
    fun createTreatment(treatment: Treatment, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.create(treatment)
                loadTreatmentsForUser(treatment.userId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error creando tratamiento"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟡 Actualizar
    fun updateTreatment(treatment: Treatment, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.update(treatment)
                loadTreatmentsForUser(treatment.userId)
                _selectedTreatment.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error actualizando tratamiento"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🔴 Eliminar - CON MANEJO MEJORADO DE ERRORES
    fun deleteTreatment(id: Long, userId: Long? = _userId.value) {
        val uid = userId ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.delete(id)
                loadTreatmentsForUser(uid)
            } catch (e: Exception) {
                _error.value = when {
                    e.message?.contains("500") == true -> {
                        "❌ No se puede eliminar este tratamiento porque tiene medicamentos asociados.\n\n💡 Ve a 'Medicamentos' y elimina primero todos los medicamentos de este tratamiento."
                    }
                    e.message?.contains("foreign key", ignoreCase = true) == true ||
                            e.message?.contains("constraint", ignoreCase = true) == true -> {
                        "❌ Este tratamiento tiene medicamentos asociados.\n\n💡 Elimina primero todos los medicamentos para poder borrar el tratamiento."
                    }
                    else -> {
                        e.message ?: "Error eliminando tratamiento"
                    }
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟣 Seleccionar uno (para editar en formulario, por ejemplo)
    fun selectTreatment(treatment: Treatment) {
        _selectedTreatment.value = treatment
    }

    fun clearSelection() {
        _selectedTreatment.value = null
    }
}