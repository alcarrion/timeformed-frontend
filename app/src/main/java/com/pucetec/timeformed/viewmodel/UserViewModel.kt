package com.pucetec.timeformed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.User
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> get() = _user

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> get() = _error

    // 🔐 LOGIN (nombre + correo)
    fun login(name: String, email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val users = repository.getAllUsers()
                val match = users.find {
                    it.name.equals(name, ignoreCase = true) &&
                            it.email.equals(email, ignoreCase = true)
                }

                if (match != null) {
                    _user.value = match
                    _error.value = null
                    onSuccess()
                } else {
                    _error.value = "Usuario no encontrado"
                }

            } catch (e: Exception) {
                _error.value = "Error de conexión al servidor"
            }
        }
    }

    // 📝 REGISTRO (nombre + correo + edad)
    fun registerUser(request: UserRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val newUser = repository.registerUser(request)
                _user.value = newUser
                _error.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al registrar usuario"
            }
        }
    }

    // 🚪 LOGOUT - Limpiar sesión
    fun logout() {
        _user.value = null
        _error.value = null
    }

    // 🧹 LIMPIAR ERRORES
    fun clearError() {
        _error.value = null
    }

    // ✅ VERIFICAR SI HAY SESIÓN ACTIVA
    fun hasActiveSession(): Boolean {
        return _user.value != null
    }

    // 👤 OBTENER USUARIO ACTUAL
    fun getCurrentUser(): User? {
        return _user.value
    }
}