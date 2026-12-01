package com.udistrital.lumi.viewmodel

import com.udistrital.lumi.R
import com.udistrital.lumi.model.TextoUi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Título, contenido y fecha como TextoUi: las notas de ejemplo se traducen y las del
// usuario se guardan tal como las escribió (TextoUi.Literal)
data class NotaDiario(
    val id: Long,
    val titulo: TextoUi,
    val contenido: TextoUi,
    val fecha: TextoUi
)

class DiarioViewModel : ViewModel() {

    var tituloActual by mutableStateOf("")
        private set

    var contenidoActual by mutableStateOf("")
        private set

    // Notas en memoria (incluye ejemplos iniciales para que la libreta luzca viva en la demo)
    val notas = mutableStateListOf(
        NotaDiario(
            id = 1L,
            titulo = TextoUi.de(R.string.diario_ej1_titulo),
            contenido = TextoUi.de(R.string.diario_ej1_contenido),
            fecha = TextoUi.de(R.string.diario_ej1_fecha)
        ),
        NotaDiario(
            id = 2L,
            titulo = TextoUi.de(R.string.diario_ej2_titulo),
            contenido = TextoUi.de(R.string.diario_ej2_contenido),
            fecha = TextoUi.de(R.string.diario_ej2_fecha)
        )
    )

    fun onTituloChange(nuevoTitulo: String) {
        tituloActual = nuevoTitulo
    }

    fun onContenidoChange(nuevoContenido: String) {
        contenidoActual = nuevoContenido
    }

    fun guardarNota(): Boolean {
        if (contenidoActual.isBlank()) return false

        val tituloFinal = tituloActual.trim()
            .takeIf { it.isNotEmpty() }
            ?.let { TextoUi.Literal(it) }
            ?: TextoUi.de(R.string.diario_nota_defecto)
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())

        notas.add(
            0,
            NotaDiario(
                id = System.currentTimeMillis(),
                titulo = tituloFinal,
                contenido = TextoUi.Literal(contenidoActual.trim()),
                fecha = TextoUi.de(R.string.diario_hoy_hora, sdf.format(Date()))
            )
        )

        tituloActual = ""
        contenidoActual = ""
        return true
    }

    fun eliminarNota(nota: NotaDiario) {
        notas.remove(nota)
    }
}