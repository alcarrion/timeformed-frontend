package com.pucetec.timeformed.viewmodel

import android.util.Log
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
        Log.d("TakeViewModel", "👤 setUserId: $userId")
        _userId.value = userId
    }

    fun loadTakesByUser(userId: Long) {
        Log.d("TakeViewModel", "📋 loadTakesByUser iniciado para userId: $userId")
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getTakesByUser(userId)
                Log.d("TakeViewModel", "✅ loadTakesByUser exitoso: ${result.size} takes")
                _takes.value = result
            } catch (e: Exception) {
                Log.e("TakeViewModel", "❌ Error en loadTakesByUser: ${e.message}")
                _error.value = e.message ?: "Error cargando tomas"
            } finally {
                _isLoading.value = false
                Log.d("TakeViewModel", "🏁 loadTakesByUser finalizado")
            }
        }
    }

    fun loadTodayTakesByUser(userId: Long) {
        Log.d("TakeViewModel", "📅 loadTodayTakesByUser iniciado para userId: $userId")
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getTodayTakesByUser(userId)
                Log.d("TakeViewModel", "✅ loadTodayTakesByUser exitoso: ${result.size} takes para hoy")
                _todayTakes.value = result

                // Log adicional de las takes que se van a mostrar
                result.forEachIndexed { index, take ->
                    Log.d("TakeViewModel", "📋 Take a mostrar $index: ID=${take.id}, fecha=${take.scheduledDateTime}, tomado=${take.wasTaken}")
                }

            } catch (e: Exception) {
                Log.e("TakeViewModel", "❌ Error en loadTodayTakesByUser: ${e.message}")
                _error.value = e.message ?: "Error cargando tomas de hoy"
            } finally {
                _isLoading.value = false
                Log.d("TakeViewModel", "🏁 loadTodayTakesByUser finalizado")
            }
        }
    }

    fun markTakeAsTaken(take: Take) {
        val uid = _userId.value ?: 1L
        Log.d("TakeViewModel", "✅ markTakeAsTaken iniciado - Take ID=${take.id}, userId actual=$uid")

        viewModelScope.launch {
            try {
                Log.d("TakeViewModel", "📤 Llamando repository.markAsTaken con userId=$uid...")
                repository.markAsTaken(take.id, uid)  // ✅ ARREGLADO: Pasar userId

                Log.d("TakeViewModel", "🔄 Actualizando estado local...")
                // Actualizar el estado local inmediatamente
                _todayTakes.value = _todayTakes.value.map { t ->
                    if (t.id == take.id) {
                        val updatedTake = t.copy(
                            wasTaken = true,
                            takenDateTime = java.time.LocalDateTime.now()
                        )
                        Log.d("TakeViewModel", "🔄 Take actualizado localmente: $updatedTake")
                        updatedTake
                    } else t
                }

                Log.d("TakeViewModel", "✅ markTakeAsTaken completado exitosamente")

            } catch (e: Exception) {
                Log.e("TakeViewModel", "❌ Error en markTakeAsTaken: ${e.message}")
                Log.e("TakeViewModel", "❌ Stack trace: ${e.stackTrace.contentToString()}")
                _error.value = e.message ?: "Error marcando toma como tomada"
            }
        }
    }

    fun clearError() {
        Log.d("TakeViewModel", "🧹 clearError llamado")
        _error.value = null
    }
}