package com.appgestion.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Estado de la pantalla de Login
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val loginExitoso: Boolean = false,
    val mensajeGeneral: String? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.value = _uiState.value.copy(
            email = nuevoEmail,
            emailError = null,
            mensajeGeneral = null
        )
    }

    fun onPasswordChange(nuevaPassword: String) {
        _uiState.value = _uiState.value.copy(
            password = nuevaPassword,
            passwordError = null,
            mensajeGeneral = null
        )
    }

    // Validación hecha en el ViewModel (NO en la pantalla)
    fun iniciarSesion() {
        val state = _uiState.value
        var hayError = false
        var errorEmail: String? = null
        var errorPass: String? = null

        if (state.email.isBlank()) {
            errorEmail = "El correo es obligatorio"
            hayError = true
        } else if (!Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(state.email)) {
            errorEmail = "Ingresa un correo válido"
            hayError = true
        }

        if (state.password.length < 6) {
            errorPass = "La contraseña debe tener al menos 6 caracteres"
            hayError = true
        }

        if (hayError) {
            _uiState.value = state.copy(
                emailError = errorEmail,
                passwordError = errorPass,
                loginExitoso = false
            )
            return
        }

        // Aquí más adelante conectarás con tu backend/microservicio
        _uiState.value = state.copy(
            loginExitoso = true,
            mensajeGeneral = "Inicio de sesión exitoso"
        )
    }

    fun resetLoginState() {
        _uiState.value = _uiState.value.copy(loginExitoso = false)
    }
}