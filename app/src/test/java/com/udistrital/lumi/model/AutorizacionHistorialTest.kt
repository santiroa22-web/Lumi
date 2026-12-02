package com.udistrital.lumi.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias del modelo [AutorizacionHistorial]. Verifican el
 * estado inicial y el comportamiento al revocar o actualizar el permiso.
 */
class AutorizacionHistorialTest {

    @Test
    fun `por defecto no esta autorizado`() {
        val a = AutorizacionHistorial()
        assertFalse(a.autorizado)
    }

    @Test
    fun `por defecto incluye conversaciones y check-ins`() {
        val a = AutorizacionHistorial()
        assertTrue(a.incluyeConversaciones)
        assertTrue(a.incluyeCheckIns)
    }

    @Test
    fun `por defecto no tiene fecha de actualizacion`() {
        val a = AutorizacionHistorial()
        assertNull(a.fechaActualizacion)
    }

    @Test
    fun `copy permite revocar manteniendo preferencias`() {
        val original = AutorizacionHistorial(
            autorizado = true,
            incluyeConversaciones = true,
            incluyeCheckIns = false,
            fechaActualizacion = 10_000L
        )
        val revocada = original.copy(autorizado = false, fechaActualizacion = 20_000L)
        assertFalse(revocada.autorizado)
        assertTrue(revocada.incluyeConversaciones)
        assertFalse(revocada.incluyeCheckIns)
        assertEquals(20_000L, revocada.fechaActualizacion)
    }

    @Test
    fun `dos autorizaciones con los mismos datos son iguales`() {
        val a = AutorizacionHistorial(autorizado = true, fechaActualizacion = 1L)
        val b = AutorizacionHistorial(autorizado = true, fechaActualizacion = 1L)
        assertEquals(a, b)
    }

    @Test
    fun `dos autorizaciones con distinta fecha no son iguales`() {
        val a = AutorizacionHistorial(autorizado = true, fechaActualizacion = 1L)
        val b = AutorizacionHistorial(autorizado = true, fechaActualizacion = 2L)
        assertNotEquals(a, b)
    }
}
