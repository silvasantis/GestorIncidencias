package com.app.incidencias.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/**
 * Preferencia de tema (Sistema / Claro / Oscuro).
 * Se guarda en SharedPreferences y se aplica con AppCompatDelegate, que recrea las Activities
 * abiertas para que el cambio sea inmediato.
 */
object TemaApp {

    private const val PREFS = "ajustes"
    private const val CLAVE_MODO = "modo_tema"

    /** Opciones en el mismo orden que se muestran en el diálogo. */
    val OPCIONES = listOf(
        "Según el sistema" to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
        "Claro" to AppCompatDelegate.MODE_NIGHT_NO,
        "Oscuro" to AppCompatDelegate.MODE_NIGHT_YES
    )

    fun modoGuardado(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(CLAVE_MODO, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    /** Llamar en Application.onCreate para que la app arranque ya con el tema elegido. */
    fun aplicarGuardado(context: Context) {
        AppCompatDelegate.setDefaultNightMode(modoGuardado(context))
    }

    fun guardarYAplicar(context: Context, modo: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putInt(CLAVE_MODO, modo) }
        AppCompatDelegate.setDefaultNightMode(modo)
    }
}
