package com.udistrital.lumi.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de las opciones predefinidas que se muestran al
 * usuario cuando solicita acompañamiento psicológico.
 */
class OpcionesAcompanamientoTest {

    @Test
    fun `hay exactamente cinco motivos posibles`() {
        assertEquals(5, OpcionesAcompanamiento.motivos.size)
    }

    @Test
    fun `los motivos incluyen Otro al final`() {
        assertEquals("Otro", OpcionesAcompanamiento.motivos.last())
    }

    @Test
    fun `los motivos no estan vacios`() {
        assertTrue(OpcionesAcompanamiento.motivos.all { it.isNotBlank() })
    }

    @Test
    fun `los motivos son unicos`() {
        val unicos = OpcionesAcompanamiento.motivos.toSet()
        assertEquals(OpcionesAcompanamiento.motivos.size, unicos.size)
    }

    @Test
    fun `hay tres modalidades`() {
        assertEquals(3, OpcionesAcompanamiento.modalidades.size)
    }

    @Test
    fun `las modalidades incluyen Videollamada Presencial y Chat`() {
        val m = OpcionesAcompanamiento.modalidades
        assertTrue(m.contains("Videollamada"))
        assertTrue(m.contains("Presencial"))
        assertTrue(m.contains("Chat con psicólogo"))
    }

    @Test
    fun `hay tres franjas horarias`() {
        assertEquals(3, OpcionesAcompanamiento.franjas.size)
    }

    @Test
    fun `las franjas son Manana Tarde y Noche`() {
        val f = OpcionesAcompanamiento.franjas
        assertTrue(f.contains("Mañana"))
        assertTrue(f.contains("Tarde"))
        assertTrue(f.contains("Noche"))
    }

    @Test
    fun `las franjas no contienen horarios numericos`() {
        // Las franjas se tratan como etiquetas de dominio, no como horas
        val tieneDigitos = OpcionesAcompanamiento.franjas.any { it.any(Char::isDigit) }
        assertFalse(tieneDigitos)
    }
}
