package com.app.incidencias.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException
import kotlin.coroutines.cancellation.CancellationException

/** La respuesta de Gemini no tiene el formato esperado o contiene valores fuera de catálogo. */
class RespuestaIAInvalidaException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Ejecuta [bloque] y envuelve el resultado en [Result].
 * A diferencia de runCatching, NO captura la cancelación de corrutinas (se relanza),
 * pero sí convierte un timeout de withTimeout en un fallo normal.
 */
suspend inline fun <T> resultado(crossinline bloque: suspend () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: TimeoutCancellationException) {
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Traduce una excepción a un mensaje legible para el usuario (sin exponer detalles internos). */
fun mensajeDeError(error: Throwable): String = when (error) {
    is TimeoutCancellationException -> "La operación tardó demasiado. Inténtalo de nuevo."
    is FirebaseNetworkException -> "Sin conexión. Revisa tu red e inténtalo de nuevo."
    is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera un momento."
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
    is FirebaseFirestoreException -> when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "No tienes permiso para realizar esta acción."
        FirebaseFirestoreException.Code.NOT_FOUND -> "La incidencia no existe."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "Servicio no disponible. Inténtalo más tarde."
        else -> "Error al acceder a los datos."
    }
    is RespuestaIAInvalidaException -> "La IA no pudo generar una sugerencia válida."
    else -> "Ha ocurrido un error inesperado."
}
