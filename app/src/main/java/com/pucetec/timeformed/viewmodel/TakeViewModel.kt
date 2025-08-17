package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.repository.TakeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TakeViewModel : ViewModel() {
    private val repository = TakeRepository()

    private val _takes = MutableStateFlow<List<Take>>(emptyList())
    val takes: StateFlow<List<Take>> = _takes

    private val _todayTakes = MutableStateFlow<List<Take>>(emptyList())
    val todayTakes: StateFlow<List<Take>> = _todayTakes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _userId = MutableStateFlow<Long?>(null)

    fun setUserId(userId: Long) {
        _userId.value = userId
    }

    fun loadTakesByUser(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getTakesByUser(userId)
                _takes.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Error cargando tomas"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadTodayTakesByUser(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getTodayTakesByUser(userId)
                _todayTakes.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Error cargando tomas de hoy"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markTakeAsTaken(take: Take, onSuccess: () -> Unit = {}) {
        val uid = _userId.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.markAsTaken(take.id, take.treatmentMedId)
                loadTodayTakesByUser(uid) // Recargar las tomas
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error marcando toma como tomada"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}