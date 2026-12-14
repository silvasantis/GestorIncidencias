package com.app.incidencias.data.repository

import com.app.incidencias.data.model.Catalogos
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.util.resultado
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Único punto de acceso a la colección "incidencias" (CRUD).
 * Todas las funciones son suspend o Flow: nunca bloquean el hilo principal.
 * Devuelven Result<T> para que el ViewModel decida qué mostrar en caso de error.
 */
class IncidenciaRepository(
    db: FirebaseFirestore = Firebase.firestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val coleccion = db.collection(COLECCION)

    // ---------- READ (tiempo real) ----------
    /** Emite la lista completa cada vez que cambia algo en Firestore. */
    fun escucharIncidencias(): Flow<List<Incidencia>> = callbackFlow {
        val registro = coleccion
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .limit(LIMITE_LISTA)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)          // el ViewModel lo recibe en .catch { }
                    return@addSnapshotListener
                }
                val lista = snapshot?.documents
                    ?.mapNotNull { it.toObject(Incidencia::class.java) }
                    .orEmpty()
                trySend(lista)
            }
        awaitClose { registro.remove() }  // se quita el listener al cerrar la pantalla
    }

    // ---------- READ (una sola) ----------
    suspend fun obtener(id: String): Result<Incidencia> = resultado {
        coleccion.document(id).get().await().toObject(Incidencia::class.java)
            ?: throw NoSuchElementException("La incidencia ya no existe")
    }

    // ---------- CREATE ----------
    /** Crea la incidencia y devuelve su id. codigo, reportadoPor, estado y fechas los fija la app. */
    suspend fun crear(nueva: Incidencia): Result<String> = resultado {
        val usuario = auth.currentUser ?: error("Sesión no iniciada")
        val email = usuario.email ?: error("La cuenta no tiene correo")
        val ref = coleccion.document() // genera el id antes de guardar
        val datos = hashMapOf(
            "codigo" to generarCodigo(ref.id),
            "titulo" to nueva.titulo.trim(),
            "descripcion" to nueva.descripcion.trim(),
            "categoria" to nueva.categoria,
            "prioridad" to nueva.prioridad,
            "estado" to Catalogos.ESTADO_INICIAL,
            "reportadoPor" to email,
            "creadoPorUid" to usuario.uid,
            "diagnosticoIA" to nueva.diagnosticoIA.trim(),
            "fechaCreacion" to FieldValue.serverTimestamp(),
            "fechaActualizacion" to FieldValue.serverTimestamp()
        )
        ref.set(datos).await()
        ref.id
    }

    // ---------- UPDATE ----------
    /** Solo modifica los campos editables (las reglas rechazan cambios en codigo, reportadoPor, etc.). */
    suspend fun actualizar(incidencia: Incidencia): Result<Unit> = resultado {
        require(incidencia.id.isNotBlank()) { "Falta el id de la incidencia" }
        val cambios = mapOf(
            "titulo" to incidencia.titulo.trim(),
            "descripcion" to incidencia.descripcion.trim(),
            "categoria" to incidencia.categoria,
            "prioridad" to incidencia.prioridad,
            "estado" to incidencia.estado,
            "diagnosticoIA" to incidencia.diagnosticoIA.trim(),
            "fechaActualizacion" to FieldValue.serverTimestamp()
        )
        coleccion.document(incidencia.id).update(cambios).await()
    }

    // ---------- DELETE ----------
    suspend fun eliminar(id: String): Result<Unit> = resultado {
        coleccion.document(id).delete().await()
    }

    private fun generarCodigo(id: String): String {
        val fecha = SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(Date())
        return "INC-$fecha-${id.take(5).uppercase(Locale.ROOT)}"   // p. ej. INC-20261214-K3F9A
    }

    companion object {
        const val COLECCION = "incidencias"
        private const val LIMITE_LISTA = 200L
    }
}
