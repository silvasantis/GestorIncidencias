package com.app.incidencias

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * Versión DEBUG (emulador / pruebas). Al ejecutar, busca en Logcat el texto
 * "Firebase App Check debug token" (tag DebugAppCheckProvider, nivel Debug).
 * Las versiones antiguas del SDK mostraban "Enter this debug secret into the allow list".
 * Registra ese token en Firebase Console > App Check > Apps > (tu app) > Administrar tokens de depuración.
 * Ese token es un secreto: no lo subas al repositorio ni lo pongas en capturas.
 */
object AppCheckInstalador {
    fun instalar() {
        Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
    }
}
