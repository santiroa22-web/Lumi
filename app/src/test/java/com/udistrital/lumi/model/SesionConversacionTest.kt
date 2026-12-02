package com.udistrital.lumi.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias del modelo [SesionConversacion].
 *
 * Verifican las propiedades derivadas (finalización y conteo de mensajes
 * del usuario) sin depender de Android ni de Firebase.
 */
class SesionConversacionTest {

    @Test
    fun `sesion sin fecha de fin no esta finalizada`() {
        val sesion = SesionConversacion(id = "s1", fechaInicio = 1_000L)
        assertFalse(sesion.estaFinalizada)
    }

    @Test
    fun `sesion con fecha de fin esta finalizada`() {
        val sesion = SesionConversacion(id = "s1", fechaInicio = 1_000L, fechaFin = 2_000L)
        assertTrue(sesion.estaFinalizada)
    }

    @Test
    fun `cantidad de mensajes del usuario ignora los mensajes de Lumi`() {
        val mensajes = listOf(
            MensajeChat(texto = "Hola", esDeLumi = false, hora = "10:00"),
            MensajeChat(texto = "Hola Juana", esDeLumi = true, hora = "10:00"),
            MensajeChat(texto = "Me siento bien", esDeLumi = false, hora = "10:01"),
            MensajeChat(texto = "Qué bueno escuchar eso", esDeLumi = true, hora = "10:01"),
            MensajeChat(texto = "Gracias", esDeLumi = false, hora = "10:02")
        )
        val sesion = SesionConversacion(
            id = "s1",
            fechaInicio = 0L,
            fechaFin = 1L,
            mensajes = mensajes
        )
        assertEquals(3, sesion.cantidadMensajesUsuario)
    }

    @Test
    fun `sesion vacia no tiene mensajes del usuario`() {
        val sesion = SesionConversacion(id = "s1", fechaInicio = 0L)
        assertEquals(0, sesion.cantidadMensajesUsuario)
    }

    @Test
    fun `cantidad de mensajes cuenta tambien los marcados como error`() {
        // Los mensajes de error siguen siendo del usuario desde el punto de
        // vista del modelo; es la UI la que decide no mostrarlos.
        val mensajes = listOf(
            MensajeChat(texto = "Hola", esDeLumi = false, hora = "10:00"),
            MensajeChat(texto = "falló", esDeLumi = false, hora = "10:01", esError = true)
        )
        val sesion = SesionConversacion(id = "s1", fechaInicio = 0L, mensajes = mensajes)
        assertEquals(2, sesion.cantidadMensajesUsuario)
    }
}
