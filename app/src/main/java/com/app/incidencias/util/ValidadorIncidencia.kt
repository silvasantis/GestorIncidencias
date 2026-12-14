package com.app.incidencias.util

import com.app.incidencias.data.model.Catalogos

enum class Campo { TITULO, DESCRIPCION, CATEGORIA, PRIORIDAD, ESTADO }

/**
 * Validación de entradas en el cliente. Es Kotlin puro (sin Android) para poder
 * probarla con JUnit. Las reglas de Firestore repiten estas restricciones en el servidor,
 * porque la validación del cliente se puede saltar.
 */
object ValidadorIncidencia {
    const val TITULO_MIN = 5
    const val TITULO_MAX = 100
    const val DESCRIPCION_MIN = 10
    const val DESCRIPCION_MAX = 2000

    fun validar(
        titulo: String,
        descripcion: String,
        categoria: String,
        prioridad: String,
        estado: String
    ): Map<Campo, String> {
        val errores = mutableMapOf<Campo, String>()
        val t = titulo.trim()
        val d = descripcion.trim()

        if (t.length !in TITULO_MIN..TITULO_MAX)
            errores[Campo.TITULO] = "El título debe tener entre $TITULO_MIN y $TITULO_MAX caracteres"
        if (d.length !in DESCRIPCION_MIN..DESCRIPCION_MAX)
            errores[Campo.DESCRIPCION] = "La descripción debe tener entre $DESCRIPCION_MIN y $DESCRIPCION_MAX caracteres"
        if (categoria !in Catalogos.CATEGORIAS)
            errores[Campo.CATEGORIA] = "Selecciona una categoría"
        if (prioridad !in Catalogos.PRIORIDADES)
            errores[Campo.PRIORIDAD] = "Selecciona una prioridad"
        if (estado !in Catalogos.ESTADOS)
            errores[Campo.ESTADO] = "Selecciona un estado"
        return errores
    }
}
