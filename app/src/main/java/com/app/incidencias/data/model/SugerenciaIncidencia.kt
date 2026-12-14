package com.app.incidencias.data.model

/** Respuesta estructurada (JSON) que devuelve Gemini a través de Firebase AI Logic. */
data class SugerenciaIncidencia(
    val descripcionClara: String,
    val categoria: String,
    val prioridad: String,
    val diagnostico: String
)
