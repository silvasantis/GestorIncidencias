package com.app.incidencias.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Documento de la colección "incidencias".
 * Todos los campos tienen valor por defecto: Firestore necesita un constructor vacío para toObject().
 * - id: lo rellena Firestore con el ID del documento (@DocumentId); no se guarda como campo.
 * - creadoPorUid, diagnosticoIA y fechas: campos de apoyo para seguridad y auditoría.
 */
data class Incidencia(
    @DocumentId val id: String = "",
    val codigo: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val prioridad: String = "",
    val estado: String = Catalogos.ESTADO_INICIAL,
    val reportadoPor: String = "",
    val creadoPorUid: String = "",
    val diagnosticoIA: String = "",
    val fechaCreacion: Timestamp? = null,
    val fechaActualizacion: Timestamp? = null
)
