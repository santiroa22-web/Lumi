package com.udistrital.lumi.model

import com.udistrital.lumi.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Pruebas unitarias del enum [EstadoSolicitud]. Aseguran que los tres
 * estados existen y que cada uno tiene su propio recurso de cadena.
 */
class EstadoSolicitudTest {

    @Test
    fun `existen exactamente tres estados`() {
        assertEquals(3, EstadoSolicitud.values().size)
    }

    @Test
    fun `estado pendiente usa la cadena esperada`() {
        assertEquals(R.string.estado_pendiente, EstadoSolicitud.PENDIENTE.etiqueta)
    }

    @Test
    fun `estado asignada usa la cadena esperada`() {
        assertEquals(R.string.estado_asignada, EstadoSolicitud.ASIGNADA.etiqueta)
    }

    @Test
    fun `estado cancelada usa la cadena esperada`() {
        assertEquals(R.string.estado_cancelada, EstadoSolicitud.CANCELADA.etiqueta)
    }

    @Test
    fun `cada estado tiene una etiqueta distinta`() {
        val etiquetas = EstadoSolicitud.values().map { it.etiqueta }.toSet()
        assertEquals(3, etiquetas.size)
    }

    @Test
    fun `valueOf devuelve el enum correcto para cada nombre`() {
        assertEquals(EstadoSolicitud.PENDIENTE, EstadoSolicitud.valueOf("PENDIENTE"))
        assertEquals(EstadoSolicitud.ASIGNADA, EstadoSolicitud.valueOf("ASIGNADA"))
        assertEquals(EstadoSolicitud.CANCELADA, EstadoSolicitud.valueOf("CANCELADA"))
    }

    @Test
    fun `los estados no son iguales entre si`() {
        assertNotEquals(EstadoSolicitud.PENDIENTE, EstadoSolicitud.ASIGNADA)
        assertNotEquals(EstadoSolicitud.ASIGNADA, EstadoSolicitud.CANCELADA)
        assertNotEquals(EstadoSolicitud.PENDIENTE, EstadoSolicitud.CANCELADA)
    }
}
