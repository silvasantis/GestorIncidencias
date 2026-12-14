package com.app.incidencias.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prueba unitaria (evidencia de validación de entradas). Ejecuta: clic derecho > Run 'ValidadorIncidenciaTest'. */
class ValidadorIncidenciaTest {

    private fun validar(
        titulo: String = "Impresora no imprime",
        descripcion: String = "La impresora del piso 2 no responde desde esta mañana",
        categoria: String = "Hardware",
        prioridad: String = "Media",
        estado: String = "Abierta"
    ) = ValidadorIncidencia.validar(titulo, descripcion, categoria, prioridad, estado)

    @Test fun datosCorrectos_sinErrores() = assertTrue(validar().isEmpty())

    @Test fun tituloCorto_error() = assertTrue(Campo.TITULO in validar(titulo = "abc"))

    @Test fun tituloSoloEspacios_error() = assertTrue(Campo.TITULO in validar(titulo = "         "))

    @Test fun descripcionDemasiadoLarga_error() =
        assertTrue(Campo.DESCRIPCION in validar(descripcion = "x".repeat(2001)))

    @Test fun categoriaFueraDeCatalogo_error() =
        assertTrue(Campo.CATEGORIA in validar(categoria = "Correo"))

    @Test fun prioridadSinTilde_error() =
        assertTrue(Campo.PRIORIDAD in validar(prioridad = "Critica"))

    @Test fun variosErrores_seAcumulan() =
        assertEquals(setOf(Campo.TITULO, Campo.ESTADO), validar(titulo = "", estado = "Cerrada").keys)
}
