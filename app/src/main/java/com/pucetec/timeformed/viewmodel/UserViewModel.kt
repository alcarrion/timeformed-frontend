package com.pucetec.timeformed.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pucetec.timeformed.model.domain.User
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val context: Context? = null // 🔧 AGREGADO: Context opcional
) : ViewModel() {

    private val repository = UserRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> get() = _user

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> get() = _error

    // 🔧 NUEVO: SharedPreferences para guardar sesión
    private val sharedPreferences by lazy {
        context?.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    }

    // 🔧 NUEVO: Verificar sesión guardada al iniciar
    fun checkSavedSession(): User? {
        return try {
            val savedUserId = sharedPreferences?.getLong("user_id", -1L) ?: -1L
            val savedName = sharedPreferences?.getString("user_name", null)
            val savedEmail = sharedPreferences?.getString("user_email", null)

            if (savedUserId != -1L && !savedName.isNullOrEmpty() && !savedEmail.isNullOrEmpty()) {
                val savedUser = User(
                    id = savedUserId,
                    name = savedName,
                    email = savedEmail,
                    age = 0 // No necesitamos edad para la sesión
                )
                _user.value = savedUser
                savedUser
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // 🔧 MODIFICADO: Login con guardado de sesión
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

                    // 🔧 NUEVO: Guardar sesión
                    saveSession(match)

                    onSuccess()
                } else {
                    _error.value = "Usuario no encontrado"
                }

            } catch (e: Exception) {
                _error.value = "Error de conexión al servidor"
            }
        }
    }

    // 📝 REGISTRO (sin cambios)
    fun registerUser(request: UserRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val newUser = repository.registerUser(request)
                _user.value = newUser
                _error.value = null

                // 🔧 NUEVO: Guardar sesión también en registro
                saveSession(newUser)

                onSuccess()
            } catch (e: Exception) {
                _error.value = "Error al registrar usuario"
            }
        }
    }

    // 🔧 NUEVO: Guardar sesión en SharedPreferences
    private fun saveSession(user: User) {
        sharedPreferences?.edit()?.apply {
            putLong("user_id", user.id)
            putString("user_name", user.name)
            putString("user_email", user.email)
            apply()
        }
    }

    // 🔧 NUEVO: Cerrar sesión (opcional)
    fun logout() {
        _user.value = null
        sharedPreferences?.edit()?.clear()?.apply()
    }

    // 🔧 NUEVO: Auto-login para notificaciones
    fun autoLoginFromNotification(userId: Long, onSuccess: () -> Unit) {
        val savedUser = checkSavedSession()
        if (savedUser != null && savedUser.id == userId) {
            onSuccess()
        } else {
            // Si no hay sesión guardada, ir al login normal
            _error.value = "Sesión expirada"
        }
    }
}