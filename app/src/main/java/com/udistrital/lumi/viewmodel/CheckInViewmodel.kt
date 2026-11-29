package com.udistrital.lumi.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

data class Carta(val id: Int, val icono: ImageVector)

class CheckInViewModel : ViewModel() {

    // --- PASO 1: ÁNIMO ---
    var animoSeleccionado by mutableStateOf<String?>(null)
        private set

    fun seleccionarAnimo(opcion: String) {
        animoSeleccionado = opcion
    }

    // --- PASO 2: PAUSA ACTIVA (JUEGO DE MEMORIA) ---
    private var semillaJuego by mutableStateOf(0)

    val cartas: List<Carta>
        get() {
            // Se recalcula cada vez que se reinicia el check-in
            val _trigger = semillaJuego
            val iconos = listOf(
                Icons.Default.FavoriteBorder,
                Icons.Default.AutoAwesome,
                Icons.Default.EmojiEvents
            )
            return (iconos + iconos).mapIndexed { i, icono -> Carta(i, icono) }.shuffled()
        }

    private var cartasActivas: List<Carta> = crearBaraja()

    fun obtenerCartas(): List<Carta> = cartasActivas

    private fun crearBaraja(): List<Carta> {
        val iconos = listOf(
            Icons.Default.FavoriteBorder,
            Icons.Default.AutoAwesome,
            Icons.Default.EmojiEvents
        )
        return (iconos + iconos).mapIndexed { i, icono -> Carta(i, icono) }.shuffled()
    }

    val encontradas = mutableStateListOf<Int>()
    val volteadas = mutableStateListOf<Int>()

    val juegoTerminado: Boolean
        get() = encontradas.size == cartasActivas.size

    fun voltearCarta(cartaId: Int) {
        val visible = cartaId in encontradas || cartaId in volteadas
        if (!visible && volteadas.size < 2) {
            volteadas.add(cartaId)
            if (volteadas.size == 2) {
                comprobarPareja()
            }
        }
    }

    private fun comprobarPareja() {
        viewModelScope.launch {
            val c1 = cartasActivas.first { it.id == volteadas[0] }
            val c2 = cartasActivas.first { it.id == volteadas[1] }
            if (c1.icono == c2.icono) {
                encontradas.addAll(volteadas)
            } else {
                delay(700)
            }
            volteadas.clear()
        }
    }

    // --- PASO 3: VÍNCULOS ---
    val respuestas = mutableStateMapOf<String, String>()

    val preguntas = listOf(
        "¿Cómo estuvo la relación con tu familia hoy?" to listOf("Muy cercana", "Tranquila", "Hubo tensión", "Me sentí incomprendido"),
        "¿Te sentiste acompañado hoy?" to listOf("Sí, apoyado", "Lo normal", "Me sentí solo"),
        "¿Hubo momentos de mucho estrés?" to listOf("No", "Un poco", "Sí, bastante")
    )

    fun seleccionarRespuesta(pregunta: String, respuesta: String) {
        respuestas[pregunta] = respuesta
    }

    // --- REINICIO Y EMPAQUETADO DE RESPUESTAS ---
    fun reiniciarCheckIn(animoInicialIndex: Int? = null) {
        animoSeleccionado = animoInicialIndex?.let { index ->
            when (index) {
                4 -> "Excelente"
                3 -> "Tranquilo"
                2 -> "Neutral"
                1 -> "Estresado"
                0 -> "Triste"
                else -> null
            }
        }
        encontradas.clear()
        volteadas.clear()
        cartasActivas = crearBaraja()
        semillaJuego += 1
        respuestas.clear()
    }

    fun animoANumero(): Int = when (animoSeleccionado) {
        "Excelente" -> 4
        "Tranquilo" -> 3
        "Neutral" -> 2
        "Estresado" -> 1
        "Triste" -> 0
        else -> 2
    }

    fun construirRegistroDetallado(): RegistroCheckInDetallado {
        val pFamilia = preguntas[0].first
        val pCompania = preguntas[1].first
        val pEstres = preguntas[2].first

        return RegistroCheckInDetallado(
            animo = animoANumero(),
            etiquetaAnimo = animoSeleccionado ?: "Neutral",
            pausaCompletada = juegoTerminado,
            relacionFamilia = respuestas[pFamilia] ?: "No registrada",
            compania = respuestas[pCompania] ?: "No registrada",
            nivelEstres = respuestas[pEstres] ?: "No registrado"
        )
    }
}