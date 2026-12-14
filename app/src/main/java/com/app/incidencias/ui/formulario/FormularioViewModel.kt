package com.app.incidencias.ui.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.incidencias.data.ai.AsistenteIAService
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.data.model.SugerenciaIncidencia
import com.app.incidencias.data.repository.AuthRepository
import com.app.incidencias.data.repository.IncidenciaRepository
import com.app.incidencias.util.Campo
import com.app.incidencias.util.ValidadorIncidencia
import com.app.incidencias.util.mensajeDeError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioUiState(
    val cargando: Boolean = false,          // leyendo / guardando / borrando en Firestore
    val consultandoIA: Boolean = false,     // esperando a Gemini
    val incidencia: Incidencia? = null,     // != null en modo edición/detalle
    val esCreador: Boolean = false,         // habilita el botón Eliminar
    val errores: Map<Campo, String> = emptyMap(),
    val sugerencia: SugerenciaIncidencia? = null
)

sealed interface EventoFormulario {
    data class AplicarSugerencia(val sugerencia: SugerenciaIncidencia) : EventoFormulario
    data class Mensaje(val texto: String) : EventoFormulario
    data class Cerrar(val texto: String) : EventoFormulario
}

class FormularioViewModel(
    private val repo: IncidenciaRepository = IncidenciaRepository(),
    private val ia: AsistenteIAService = AsistenteIAService(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(FormularioUiState())
    val estado: StateFlow<FormularioUiState> = _estado.asStateFlow()

    private val _eventos = MutableSharedFlow<EventoFormulario>()
    val eventos: SharedFlow<EventoFormulario> = _eventos.asSharedFlow()

    private var cargada = false

    /** true cuando la Activity ya volcó la incidencia cargada en los campos (no repetir tras rotar). */
    var camposRellenados = false

    /** Modo edición: carga una sola vez (sobrevive a la rotación de pantalla). */
    fun cargar(id: String) {
        if (cargada) return
        cargada = true
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            repo.obtener(id)
                .onSuccess { inc ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            incidencia = inc,
                            esCreador = inc.creadoPorUid == authRepo.usuarioActual?.uid
                        )
                    }
                }
                .onFailure {
                    _estado.update { s -> s.copy(cargando = false) }
                    _eventos.emit(EventoFormulario.Cerrar(mensajeDeError(it)))
                }
        }
    }

    fun guardar(
        titulo: String,
        descripcion: String,
        categoria: String,
        prioridad: String,
        estadoIncidencia: String,
        diagnostico: String
    ) {
        if (_estado.value.cargando) return  // evita doble pulsación
        val errores = ValidadorIncidencia.validar(titulo, descripcion, categoria, prioridad, estadoIncidencia)
        _estado.update { it.copy(errores = errores) }
        if (errores.isNotEmpty()) return

        val original = _estado.value.incidencia
        val datos = (original ?: Incidencia()).copy(
            titulo = titulo,
            descripcion = descripcion,
            categoria = categoria,
            prioridad = prioridad,
            estado = estadoIncidencia,
            diagnosticoIA = diagnostico.take(ValidadorIncidencia.DESCRIPCION_MAX)
        )

        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val resultado = if (original == null) repo.crear(datos).map { "Incidencia creada" }
            else repo.actualizar(datos).map { "Cambios guardados" }
            _estado.update { it.copy(cargando = false) }
            resultado
                .onSuccess { _eventos.emit(EventoFormulario.Cerrar(it)) }
                .onFailure { _eventos.emit(EventoFormulario.Mensaje(mensajeDeError(it))) }
        }
    }

    fun pedirSugerencia(titulo: String, descripcion: String) {
        if (_estado.value.consultandoIA) return
        if (descripcion.trim().length < ValidadorIncidencia.DESCRIPCION_MIN) {
            _estado.update {
                it.copy(errores = mapOf(Campo.DESCRIPCION to "Describe el problema (mín. ${ValidadorIncidencia.DESCRIPCION_MIN} caracteres) para que la IA pueda ayudarte"))
            }
            return
        }
        _estado.update { it.copy(consultandoIA = true, sugerencia = null) }
        viewModelScope.launch {
            ia.sugerir(titulo, descripcion)
                .onSuccess { s -> _estado.update { it.copy(consultandoIA = false, sugerencia = s) } }
                .onFailure { e ->
                    _estado.update { it.copy(consultandoIA = false) }
                    _eventos.emit(EventoFormulario.Mensaje(mensajeDeError(e)))
                }
        }
    }

    /** El usuario decide si acepta la sugerencia (la IA nunca guarda nada por sí sola). */
    fun aplicarSugerencia() {
        val s = _estado.value.sugerencia ?: return
        viewModelScope.launch { _eventos.emit(EventoFormulario.AplicarSugerencia(s)) }
        _estado.update { it.copy(sugerencia = null) }
    }

    fun descartarSugerencia() = _estado.update { it.copy(sugerencia = null) }

    fun eliminar() {
        val inc = _estado.value.incidencia ?: return
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            repo.eliminar(inc.id)
                .onSuccess { _eventos.emit(EventoFormulario.Cerrar("Incidencia ${inc.codigo} eliminada")) }
                .onFailure {
                    _estado.update { s -> s.copy(cargando = false) }
                    _eventos.emit(EventoFormulario.Mensaje(mensajeDeError(it)))
                }
        }
    }
}
