package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.repository.MedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedViewModel : ViewModel() {

    private val repository = MedRepository()

    // Estado UI
    private val _meds = MutableStateFlow<List<Med>>(emptyList())
    val meds: StateFlow<List<Med>> = _meds

    private val _selectedMed = MutableStateFlow<Med?>(null)
    val selectedMed: StateFlow<Med?> = _selectedMed

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Guarda el usuario actual para no pasarlo siempre (si prefieres, puedes omitir esto y pasar userId en cada llamada)
    private val _userId = MutableStateFlow<Long?>(null)
    val userId: StateFlow<Long?> = _userId

    fun setUserId(id: Long) {
        _userId.value = id
        // Opcional: cargar de una vez
        loadMedsForUser(id)
    }

    // 🔵 Listar medicamentos del usuario
    fun loadMeds() {
        val uid = _userId.value ?: run {
            _error.value = "No hay usuario seleccionado."
            return
        }
        loadMedsForUser(uid)
    }

    fun loadMedsForUser(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _meds.value = repository.listByUser(userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Error desconocido al cargar medicamentos."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟢 Crear un nuevo medicamento (con userId)
    fun createMed(name: String, description: String, userId: Long? = _userId.value, onSuccess: () -> Unit = {}) {
        val uid = userId ?: run {
            _error.value = "No hay usuario seleccionado para crear el medicamento."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // id = 0 para creación (el backend asigna el id)
                repository.create(Med(id = 0, name = name, description = description, userId = uid))
                loadMedsForUser(uid)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error creando el medicamento."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟡 Actualizar un medicamento existente (requiere userId)
    fun updateMed(id: Long, name: String, description: String, userId: Long? = _userId.value, onSuccess: () -> Unit = {}) {
        val uid = userId ?: run {
            _error.value = "No hay usuario seleccionado para actualizar el medicamento."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.update(id, Med(id = id, name = name, description = description, userId = uid))
                loadMedsForUser(uid)
                _selectedMed.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error actualizando el medicamento."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🔴 Eliminar un medicamento por ID
    fun deleteMed(id: Long) {
        val uid = _userId.value
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.delete(id)
                // Si conocemos el usuario, refrescamos su lista; si no, solo limpiamos selección
                if (uid != null) loadMedsForUser(uid) else _selectedMed.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Error eliminando el medicamento."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🟣 Obtener medicamento por ID y guardar en _selectedMed
    fun selectMed(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _selectedMed.value = repository.getById(id)
            } catch (e: Exception) {
                _error.value = e.message ?: "Error obteniendo el medicamento."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ⚪ Cancelar selección
    fun clearSelection() {
        _selectedMed.value = null
    }
}
