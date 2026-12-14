package com.app.incidencias.data.model

/**
 * Valores permitidos. Son los MISMOS que validan las reglas de Firestore (firestore.rules)
 * y el esquema JSON de Gemini: si cambias uno, cámbialo en los tres sitios.
 */
object Catalogos {
    val CATEGORIAS = listOf("Redes", "Software", "Hardware", "Equipo")
    val PRIORIDADES = listOf("Baja", "Media", "Alta", "Crítica")
    val ESTADOS = listOf("Abierta", "En progreso", "Resuelta")

    const val ESTADO_INICIAL = "Abierta"
}
