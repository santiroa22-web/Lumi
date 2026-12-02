package com.udistrital.lumi.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de [PerfilUsuario]. Verifican el estado inicial y la
 * marca `estaVacio` que se usa para decidir si hay que inicializar el
 * documento en Firestore.
 */
class PerfilUsuarioTest {

    @Test
    fun `perfil por defecto esta vacio`() {
        val p = PerfilUsuario()
        assertTrue(p.estaVacio)
    }

    @Test
    fun `un perfil con solo nombre no esta vacio`() {
        val p = PerfilUsuario(nombre = "Juana")
        assertFalse(p.estaVacio)
    }

    @Test
    fun `un perfil con solo meta diaria no esta vacio`() {
        val p = PerfilUsuario(metaDiaria = "Dormir 8 horas")
        assertFalse(p.estaVacio)
    }

    @Test
    fun `un perfil con solo metas seleccionadas no esta vacio`() {
        val p = PerfilUsuario(metasSeleccionadas = listOf("Sueño"))
        assertFalse(p.estaVacio)
    }

    @Test
    fun `un perfil con solo fecha de registro no esta vacio`() {
        val p = PerfilUsuario(fechaRegistro = 1L)
        assertFalse(p.estaVacio)
    }

    @Test
    fun `dos perfiles con los mismos datos son iguales`() {
        val a = PerfilUsuario(
            nombre = "Juana",
            metaDiaria = "Hacer pausas",
            metasSeleccionadas = listOf("Manejo del estrés"),
            fechaRegistro = 10L,
            fechaUltimaActualizacion = 20L
        )
        val b = a.copy()
        assertEquals(a, b)
    }

    @Test
    fun `copy preserva el resto de campos`() {
        val original = PerfilUsuario(nombre = "Juana", metaDiaria = "A")
        val cambiado = original.copy(metaDiaria = "B")
        assertEquals("Juana", cambiado.nombre)
        assertEquals("B", cambiado.metaDiaria)
    }
}
