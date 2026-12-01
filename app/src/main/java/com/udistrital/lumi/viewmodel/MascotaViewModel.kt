package com.udistrital.lumi.viewmodel

import com.udistrital.lumi.model.TextoUi
import com.udistrital.lumi.R
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel

data class ComidaMascota(
    @StringRes val nombre: Int,
    val emoji: String,
    val energiaDelta: Int,
    val felicidadDelta: Int
)

data class ColorMascotaOpcion(
    val nombre: String,
    val colorClaro: Color,
    val colorPrincipal: Color
)

enum class AccesorioMascota(@StringRes val etiqueta: Int) {
    NINGUNO(R.string.acc_ninguno),
    ESTRELLA(R.string.acc_estrella),
    AUDIFONOS(R.string.acc_audifonos),
    GORRITO(R.string.acc_gorrito),
    CORBATIN(R.string.acc_corbatin)
}

class MascotaViewModel : ViewModel() {

    var saciedad by mutableIntStateOf(72)
        private set
    var felicidad by mutableIntStateOf(80)
        private set
    var vinculo by mutableIntStateOf(65)
        private set
    var experiencia by mutableIntStateOf(40)
        private set
    var nivel by mutableIntStateOf(3)
        private set

    var nombreMascota by mutableStateOf("Lumi")
    var colorSeleccionadoIndex by mutableIntStateOf(0)
    var accesorioSeleccionado by mutableStateOf(AccesorioMascota.ESTRELLA)

    val coloresDisponibles = listOf(
        ColorMascotaOpcion("Lavanda", Color(0xFFD6DCFF), Color(0xFF9EA9F0)),
        ColorMascotaOpcion("Menta", Color(0xFFC8F7EA), Color(0xFF4FD1B5)),
        ColorMascotaOpcion("Durazno", Color(0xFFFFDFD3), Color(0xFFF4978E)),
        ColorMascotaOpcion("Cielo", Color(0xFFD0EBFF), Color(0xFF74C0FC)),
        ColorMascotaOpcion("Sol", Color(0xFFFFF3BF), Color(0xFFFCC419))
    )

    val menuComidas = listOf(
        ComidaMascota(R.string.comida_fruta, "🍓", energiaDelta = 15, felicidadDelta = 5),
        ComidaMascota(R.string.comida_te, "🍵", energiaDelta = 10, felicidadDelta = 10),
        ComidaMascota(R.string.comida_galleta, "🍪", energiaDelta = 20, felicidadDelta = 8)
    )

    var rachaInteraccionDias by mutableIntStateOf(4)
        private set
    var interaccionHoyRegistrada by mutableStateOf(false)
        private set

    var mensajeReaccion by mutableStateOf<TextoUi>(TextoUi.de(R.string.masc_hola))
        private set
    var ultimaAnimacion by mutableStateOf("idle")
        private set

    @get:StringRes
    val estadoAnimoTexto: Int
        get() = when {
            saciedad < 30 -> R.string.masc_estado_hambre
            felicidad < 35 -> R.string.masc_estado_bajita
            felicidad >= 85 && saciedad >= 75 -> R.string.masc_estado_radiante
            else -> R.string.masc_estado_tranquila
        }

    fun alimentar(comida: ComidaMascota) {
        saciedad = (saciedad + comida.energiaDelta).coerceIn(0, 100)
        felicidad = (felicidad + comida.felicidadDelta).coerceIn(0, 100)
        vinculo = (vinculo + 3).coerceIn(0, 100)
        ganarExperiencia(15)
        registrarInteraccionDiaria()
        ultimaAnimacion = "comer"
        mensajeReaccion = TextoUi.de(R.string.masc_que_rico, TextoUi.de(comida.nombre), comida.emoji, comida.energiaDelta)
    }

    fun completarJuego(puntosObtenidos: Int) {
        val bonusFelicidad = (10 + puntosObtenidos * 2).coerceAtMost(25)
        val bonusVinculo = (6 + puntosObtenidos).coerceAtMost(15)
        felicidad = (felicidad + bonusFelicidad).coerceIn(0, 100)
        vinculo = (vinculo + bonusVinculo).coerceIn(0, 100)
        saciedad = (saciedad - 8).coerceIn(0, 100)
        ganarExperiencia(25)
        registrarInteraccionDiaria()
        ultimaAnimacion = "jugar"
        mensajeReaccion = TextoUi.de(R.string.masc_jugar_maximo, bonusFelicidad)
    }

    fun acariciarMascota() {
        felicidad = (felicidad + 5).coerceIn(0, 100)
        vinculo = (vinculo + 4).coerceIn(0, 100)
        ganarExperiencia(10)
        registrarInteraccionDiaria()
        ultimaAnimacion = "mimo"
        mensajeReaccion = TextoUi.de(R.string.masc_ronronea, nombreMascota)
    }

    fun guardarPersonalizacion(nuevoNombre: String, colorIndex: Int, accesorio: AccesorioMascota) {
        if (nuevoNombre.isNotBlank()) {
            nombreMascota = nuevoNombre.trim()
        }
        colorSeleccionadoIndex = colorIndex.coerceIn(0, coloresDisponibles.lastIndex)
        accesorioSeleccionado = accesorio
        mensajeReaccion = TextoUi.de(R.string.masc_nuevo_estilo)
    }

    fun registrarInteraccionDiaria() {
        if (!interaccionHoyRegistrada) {
            interaccionHoyRegistrada = true
            rachaInteraccionDias += 1
        }
    }

    private fun ganarExperiencia(puntos: Int) {
        experiencia += puntos
        if (experiencia >= 100) {
            nivel += experiencia / 100
            experiencia %= 100
        }
    }
}