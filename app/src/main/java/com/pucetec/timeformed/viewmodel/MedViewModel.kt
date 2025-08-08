package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.model.dto.MedRequest
import com.pucetec.timeformed.repository.MedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedViewModel : ViewModel() {

    private val repository = MedRepository()

    private val _meds = MutableStateFlow<List<Med>>(emptyList())
    val meds: StateFlow<List<Med>> = _meds

    private val _selectedMed = MutableStateFlow<Med?>(null)
    val selectedMed: StateFlow<Med?> = _selectedMed

    // 🔵 Listar todos los medicamentos
    fun loadMeds() {
        viewModelScope.launch {
            _meds.value = repository.getAll()
        }
    }

    // 🟢 Crear un nuevo medicamento
    fun createMed(name: String, description: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.create(MedRequest(name, description))
            loadMeds()
            onSuccess()
        }
    }

    // 🟡 Actualizar un medicamento existente
    fun updateMed(id: Long, name: String, description: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.update(id, MedRequest(name, description))
            loadMeds()
            _selectedMed.value = null
            onSuccess()
        }
    }

    // 🔴 Eliminar un medicamento por ID
    fun deleteMed(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            loadMeds()
        }
    }

    // 🟣 Obtener medicamento por ID y guardar en _selectedMed
    fun selectMed(id: Long) {
        viewModelScope.launch {
            _selectedMed.value = repository.getById(id)
        }
    }

    // ⚪ Cancelar selección
    fun clearSelection() {
        _selectedMed.value = null
    }
}
