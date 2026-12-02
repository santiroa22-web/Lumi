package com.udistrital.lumi.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de [SolicitudAcompanamiento]: valores por defecto,
 * igualdad y copia inmutable.
 */
class SolicitudAcompanamientoTest {

    private fun demo(
        id: String = "sol-1",
        fecha: Long = 1_000L,
        autoriza: Boolean = false,
        estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE
    ) = SolicitudAcompanamiento(
        id = id,
        fechaCreacion = fecha,
        motivo = "Ansiedad o estrés",
        descripcion = "Me cuesta dormir",
        modalidad = "Videollamada",
        franjaHoraria = "Mañana",
        telefonoContacto = "3001234567",
        estado = estado,
        autorizaHistorial = autoriza
    )

    @Test
    fun `estado por defecto es pendiente`() {
        val s = SolicitudAcompanamiento(
            id = "x",
            fechaCreacion = 0L,
            motivo = "Otro",
            descripcion = "",
            modalidad = "Chat con psicólogo",
            franjaHoraria = "Noche",
            telefonoContacto = ""
        )
        assertEquals(EstadoSolicitud.PENDIENTE, s.estado)
    }

    @Test
    fun `autorizaHistorial por defecto es falso`() {
        val s = SolicitudAcompanamiento(
            id = "x",
            fechaCreacion = 0L,
            motivo = "Otro",
            descripcion = "",
            modalidad = "Chat con psicólogo",
            franjaHoraria = "Noche",
            telefonoContacto = ""
        )
        assertFalse(s.autorizaHistorial)
    }

    @Test
    fun `dos solicitudes con el mismo contenido son iguales`() {
        val a = demo()
        val b = demo()
        assertEquals(a, b)
    }

    @Test
    fun `copy cambia solo el campo indicado`() {
        val original = demo(estado = EstadoSolicitud.PENDIENTE)
        val asignada = original.copy(estado = EstadoSolicitud.ASIGNADA)
        assertEquals(EstadoSolicitud.ASIGNADA, asignada.estado)
        assertEquals(original.id, asignada.id)
        assertEquals(original.motivo, asignada.motivo)
    }

    @Test
    fun `una solicitud con autorizacion mantiene esa marca al copiar`() {
        val con = demo(autoriza = true)
        val sin = con.copy(autorizaHistorial = false)
        assertTrue(con.autorizaHistorial)
        assertFalse(sin.autorizaHistorial)
    }
}
