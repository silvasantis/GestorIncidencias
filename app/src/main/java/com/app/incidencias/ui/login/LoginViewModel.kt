package com.app.incidencias.ui.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.incidencias.data.repository.AuthRepository
import com.app.incidencias.util.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    data object Inactivo : LoginUiState
    data object Cargando : LoginUiState
    data object Exito : LoginUiState
    data class Error(val mensaje: String) : LoginUiState
}

class LoginViewModel(
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<LoginUiState>(LoginUiState.Inactivo)
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    val haySesion: Boolean get() = authRepo.usuarioActual != null

    fun iniciarSesion(email: String, password: String) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _estado.value = LoginUiState.Error("Escribe un correo válido"); return
        }
        if (password.length < 6) {
            _estado.value = LoginUiState.Error("La contraseña debe tener al menos 6 caracteres"); return
        }
        _estado.value = LoginUiState.Cargando
        viewModelScope.launch {
            authRepo.iniciarSesion(email, password)
                .onSuccess { _estado.value = LoginUiState.Exito }
                .onFailure { _estado.value = LoginUiState.Error(mensajeDeError(it)) }
        }
    }
}
