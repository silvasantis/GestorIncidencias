package com.app.incidencias.data.repository

import com.app.incidencias.util.resultado
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await

/**
 * Autenticación con correo y contraseña. Es una app interna: las cuentas de empleados
 * se crean desde Firebase Console > Authentication (no hay autoregistro).
 */
class AuthRepository(private val auth: FirebaseAuth = Firebase.auth) {

    val usuarioActual: FirebaseUser? get() = auth.currentUser

    suspend fun iniciarSesion(email: String, password: String): Result<FirebaseUser> = resultado {
        auth.signInWithEmailAndPassword(email.trim(), password).await().user
            ?: error("No se pudo iniciar sesión")
    }

    fun cerrarSesion() = auth.signOut()
}
