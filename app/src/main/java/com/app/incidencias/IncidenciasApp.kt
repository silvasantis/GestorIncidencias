package com.app.incidencias

import android.app.Application
import com.app.incidencias.util.TemaApp
import com.google.firebase.Firebase
import com.google.firebase.initialize

/**
 * Clase Application: se ejecuta una sola vez al arrancar la app.
 * Aplica el tema guardado (claro/oscuro), inicializa Firebase e instala App Check
 * ANTES de cualquier llamada a Firestore o a Gemini.
 * AppCheckInstalador tiene dos versiones: src/debug (proveedor debug) y src/release (Play Integrity).
 */
class IncidenciasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TemaApp.aplicarGuardado(this)
        Firebase.initialize(this)
        AppCheckInstalador.instalar()
    }
}
