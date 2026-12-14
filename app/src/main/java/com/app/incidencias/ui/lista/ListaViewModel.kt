package com.app.incidencias.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.data.repository.AuthRepository
import com.app.incidencias.data.repository.IncidenciaRepository
import com.app.incidencias.util.mensajeDeError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface ListaUiState {
    data object Cargando : ListaUiState
    data class Exito(val incidencias: List<Incidencia>) : ListaUiState
    data class Error(val mensaje: String) : ListaUiState
}

class ListaViewModel(
    private val repo: IncidenciaRepository = IncidenciaRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<ListaUiState>(ListaUiState.Cargando)
    val estado: StateFlow<ListaUiState> = _estado.asStateFlow()

    /** Mensajes de un solo uso (Snackbar). */
    private val _mensajes = MutableSharedFlow<String>()
    val mensajes: SharedFlow<String> = _mensajes.asSharedFlow()

    val uidActual: String? get() = authRepo.usuarioActual?.uid

    private var escucha: Job? = null

    init { escuchar() }

    fun escuchar() {
        escucha?.cancel()
        _estado.value = ListaUiState.Cargando
        escucha = viewModelScope.launch {
            repo.escucharIncidencias()
                .catch { _estado.value = ListaUiState.Error(mensajeDeError(it)) }
                .collect { _estado.value = ListaUiState.Exito(it) }
        }
    }

    fun eliminar(incidencia: Incidencia) {
        viewModelScope.launch {
            repo.eliminar(incidencia.id)
                .onSuccess { _mensajes.emit("Incidencia ${incidencia.codigo} eliminada") }
                .onFailure { _mensajes.emit(mensajeDeError(it)) }
        }
    }

    fun cerrarSesion() {
        escucha?.cancel()
        authRepo.cerrarSesion()
    }
}
