package com.udistrital.lumi.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.udistrital.lumi.model.notificaciones.NotificacionesLumi
import com.udistrital.lumi.model.DatosDePrueba
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class RegistroCheckInDetallado(
    val animo: Int,
    val etiquetaAnimo: String,
    val pausaCompletada: Boolean,
    val relacionFamilia: String,
    val compania: String,
    val nivelEstres: String
)

class HomeViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private var appContext: Context? = null

    var nombreUsuario by mutableStateOf(extraerNombreDeUsuario(auth.currentUser))
        private set

    var diasRacha by mutableIntStateOf(0)
        private set

    var checkInCompletadoHoy by mutableStateOf(false)
        private set

    var rachaPerdida by mutableStateOf(false)
        private set

    var mostrarDetalleRacha by mutableStateOf(true)
        private set

    var fechaHoyIso by mutableStateOf(obtenerFechaIsoHoy())
        private set

    // Historial de estados de ánimo: "yyyy-MM-dd" -> 0..4
    val historialAnimos = mutableStateMapOf<String, Int>()

    // Historial completo con las preguntas del check-in: "yyyy-MM-dd" -> RegistroCheckInDetallado
    val historialDetallado = mutableStateMapOf<String, RegistroCheckInDetallado>()

    val indiceHoy = 8
    val etiquetasDias = mutableStateListOf<String>().apply {
        addAll(generarEtiquetas14Dias(obtenerFechaIsoHoy()))
    }

    val diasCompletados = mutableStateListOf<Boolean>().apply {
        repeat(14) { add(false) }
    }

    var animoSeleccionado by mutableStateOf<Int?>(null)
        private set

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        nombreUsuario = extraerNombreDeUsuario(firebaseAuth.currentUser)
        appContext?.let { sincronizarConRelojDispositivo(it) }
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
    }

    fun sincronizarConRelojDispositivo(context: Context) {
        appContext = context.applicationContext
        val prefs = context.getSharedPreferences(nombrePrefsUsuario(), Context.MODE_PRIVATE)

        val hoyIso = obtenerFechaIsoHoy()
        fechaHoyIso = hoyIso

        // Cargar historial básico
        historialAnimos.clear()
        val historialRaw = prefs.getString("historial_animos", "") ?: ""
        if (historialRaw.isNotBlank()) {
            historialRaw.split(";").forEach { par ->
                val partes = par.split(":")
                if (partes.size == 2) {
                    val valor = partes[1].toIntOrNull()
                    if (valor != null) {
                        historialAnimos[partes[0]] = valor
                    }
                }
            }
        }

        // Cargar historial detallado (preguntas de vínculos, estrés y pausa activa)
        historialDetallado.clear()
        val detalladoRaw = prefs.getString("historial_detallado", "") ?: ""
        if (detalladoRaw.isNotBlank()) {
            detalladoRaw.split(";;").forEach { registro ->
                val kv = registro.split("=")
                if (kv.size == 2) {
                    val fecha = kv[0]
                    val campos = kv[1].split("|")
                    if (campos.size == 6) {
                        val animoVal = campos[0].toIntOrNull() ?: 2
                        historialDetallado[fecha] = RegistroCheckInDetallado(
                            animo = animoVal,
                            etiquetaAnimo = campos[1],
                            pausaCompletada = campos[2].toBoolean(),
                            relacionFamilia = campos[3],
                            compania = campos[4],
                            nivelEstres = campos[5]
                        )
                        historialAnimos[fecha] = animoVal
                    }
                }
            }
        }

        val ultimaFechaIso = prefs.getString("ultima_fecha_checkin", null)
        val rachaGuardada = prefs.getInt("dias_racha", 0)

        if (ultimaFechaIso == null) {
            diasRacha = 0
            checkInCompletadoHoy = false
            rachaPerdida = false
            animoSeleccionado = null
        } else {
            val diasDiferencia = calcularDiasEntre(ultimaFechaIso, hoyIso)
            when {
                diasDiferencia <= 0L -> {
                    diasRacha = rachaGuardada
                    checkInCompletadoHoy = true
                    rachaPerdida = false
                    animoSeleccionado = historialAnimos[hoyIso] ?: animoSeleccionado
                }
                diasDiferencia == 1L -> {
                    diasRacha = rachaGuardada
                    checkInCompletadoHoy = false
                    rachaPerdida = false
                    animoSeleccionado = null
                }
                else -> {
                    diasRacha = 0
                    checkInCompletadoHoy = false
                    rachaPerdida = rachaGuardada > 0
                    animoSeleccionado = null
                    prefs.edit().putInt("dias_racha", 0).apply()
                }
            }
        }

        actualizarTira14Dias(hoyIso)
    }

    private fun nombrePrefsUsuario(): String {
        val uid = auth.currentUser?.uid ?: "invitado"
        return "lumi_racha_$uid"
    }

    private fun guardarEnPreferencias() {
        val ctx = appContext ?: return
        val prefs = ctx.getSharedPreferences(nombrePrefsUsuario(), Context.MODE_PRIVATE)
        val historialSerializado = historialAnimos.entries.joinToString(";") { "${it.key}:${it.value}" }
        val detalladoSerializado = historialDetallado.entries.joinToString(";;") { (fecha, reg) ->
            "$fecha=${reg.animo}|${reg.etiquetaAnimo}|${reg.pausaCompletada}|${reg.relacionFamilia}|${reg.compania}|${reg.nivelEstres}"
        }
        val ultimaFecha = historialAnimos.keys.maxOrNull()

        prefs.edit()
            .putInt("dias_racha", diasRacha)
            .putString("historial_animos", historialSerializado)
            .putString("historial_detallado", detalladoSerializado)
            .apply {
                if (ultimaFecha != null) {
                    putString("ultima_fecha_checkin", ultimaFecha)
                }
            }
            .apply()
    }

    private fun actualizarTira14Dias(hoyIso: String) {
        val nuevasEtiquetas = generarEtiquetas14Dias(hoyIso)
        etiquetasDias.clear()
        etiquetasDias.addAll(nuevasEtiquetas)

        val cal = parsearFechaIso(hoyIso)
        cal.add(Calendar.DAY_OF_YEAR, -indiceHoy)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        for (i in 0 until 14) {
            val fechaDia = sdf.format(cal.time)
            diasCompletados[i] = historialAnimos.containsKey(fechaDia)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    private fun extraerNombreDeUsuario(user: com.google.firebase.auth.FirebaseUser?): String {
        val display = user?.displayName?.trim()
        if (!display.isNullOrEmpty()) {
            return display.split(" ").first().replaceFirstChar { it.uppercase() }
        }
        val email = user?.email?.trim()
        if (!email.isNullOrEmpty() && email.contains("@")) {
            val aliasCorreo = email.substringBefore("@")
                .substringBefore(".")
                .replace(Regex("[0-9]"), "")
                .trim()
            if (aliasCorreo.isNotEmpty()) {
                return aliasCorreo.replaceFirstChar { it.uppercase() }
            }
            return email.substringBefore("@").replaceFirstChar { it.uppercase() }
        }
        return DatosDePrueba.NOMBRE_USUARIO
    }

    fun actualizarNombreUsuario(nombreOCorreo: String) {
        val limpio = nombreOCorreo.trim()
        if (limpio.isNotEmpty()) {
            val base = if (limpio.contains("@")) {
                limpio.substringBefore("@").substringBefore(".").replace(Regex("[0-9]"), "")
            } else {
                limpio.split(" ").first()
            }
            if (base.isNotEmpty()) {
                nombreUsuario = base.replaceFirstChar { it.uppercase() }
            }
        }
    }

    val mensajeLumi: String
        get() = when {
            rachaPerdida && !checkInCompletadoHoy ->
                "¡No pasa nada, $nombreUsuario! Pasó más de un día sin registro y la racha volvió a 0, pero hoy es un buen momento para volver a empezar 💪"
            !checkInCompletadoHoy && diasRacha == 0 ->
                "¡Hola $nombreUsuario! Haz tu registro emocional de hoy para iniciar tu racha en Lumi 🔥"
            !checkInCompletadoHoy ->
                "¡Hola $nombreUsuario! Tu racha de $diasRacha días te espera. Completa tu registro de hoy para mantener la llama encendida 🔥"
            animoSeleccionado != null && animoSeleccionado!! <= 1 ->
                "Gracias por contarme cómo te sientes hoy, $nombreUsuario. Recuerda que puedes hacer una pausa de respiración o escribir en tu diario 💚"
            else ->
                "¡Racha del día completada, $nombreUsuario! Tu emoción y respuestas de hoy ya quedaron registradas ✨"
        }

    val consejoDelDia: Pair<String, String>
        get() = when {
            animoSeleccionado != null && animoSeleccionado!! <= 1 ->
                "Inhala en 4 segundos, sostén 3 y exhala en 4. Baja el ritmo un momento." to "Calma tu sistema nervioso al instante."
            animoSeleccionado != null && animoSeleccionado!! >= 4 ->
                "Aprovecha esta buena energía para escribir 3 cosas por las que te sientas agradecido hoy." to "Refuerza tu bienestar emocional."
            else ->
                "Tómate 5 minutos para respirar profundamente antes de empezar tu siguiente tarea." to "Reduce el estrés instantáneamente."
        }

    fun seleccionarAnimo(
        animo: Int,
        onIniciarCheckIn: (Int) -> Unit,
        onYaCompletado: () -> Unit
    ) {
        if (checkInCompletadoHoy) {
            onYaCompletado()
            return
        }
        animoSeleccionado = animo
        onIniciarCheckIn(animo)
    }

    fun fijarAnimoTemporal(animo: Int) {
        if (!checkInCompletadoHoy) {
            animoSeleccionado = animo
        }
    }

    fun completarRachaHoy(detalle: RegistroCheckInDetallado? = null) {
        val hoyIso = obtenerFechaIsoHoy()
        fechaHoyIso = hoyIso
        val animoFinal = detalle?.animo ?: animoSeleccionado ?: 2

        if (!checkInCompletadoHoy) {
            checkInCompletadoHoy = true
            rachaPerdida = false
            diasRacha += 1
            animoSeleccionado = animoFinal
            historialAnimos[hoyIso] = animoFinal
            if (detalle != null) {
                historialDetallado[hoyIso] = detalle
            }
            diasCompletados[indiceHoy] = true
            guardarEnPreferencias()
            appContext?.let { NotificacionesLumi.rachaCompletada(it, diasRacha) }
        }
    }

    fun toggleDetalleRacha() {
        mostrarDetalleRacha = !mostrarDetalleRacha
    }

    fun simularNuevoDiaParaDemo(): String {
        val ctx = appContext
        val cal = parsearFechaIso(fechaHoyIso)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val ayerIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val antierIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)

        return when {
            checkInCompletadoHoy -> {
                checkInCompletadoHoy = false
                animoSeleccionado = null
                historialAnimos.remove(fechaHoyIso)
                historialDetallado.remove(fechaHoyIso)
                if (!historialAnimos.containsKey(ayerIso)) {
                    historialAnimos[ayerIso] = 3
                }
                diasCompletados[indiceHoy] = false
                if (ctx != null) {
                    ctx.getSharedPreferences(nombrePrefsUsuario(), Context.MODE_PRIVATE)
                        .edit()
                        .putString("ultima_fecha_checkin", ayerIso)
                        .putInt("dias_racha", diasRacha)
                        .apply()
                }
                "Demo: Nuevo día disponible (racha actual: $diasRacha)"
            }
            !rachaPerdida -> {
                rachaPerdida = true
                diasRacha = 0
                if (ctx != null) {
                    ctx.getSharedPreferences(nombrePrefsUsuario(), Context.MODE_PRIVATE)
                        .edit()
                        .putString("ultima_fecha_checkin", antierIso)
                        .putInt("dias_racha", 0)
                        .apply()
                }
                "Demo: Pasaron +24h sin registro → Racha en 0"
            }
            else -> {
                rachaPerdida = false
                diasRacha = 1
                if (ctx != null) {
                    ctx.getSharedPreferences(nombrePrefsUsuario(), Context.MODE_PRIVATE)
                        .edit()
                        .putString("ultima_fecha_checkin", ayerIso)
                        .putInt("dias_racha", 1)
                        .apply()
                }
                "Demo: Listo para iniciar nueva racha hoy"
            }
        }
    }

    companion object {
        fun obtenerFechaIsoHoy(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(Calendar.getInstance().time)
        }

        fun parsearFechaIso(fechaIso: String): Calendar {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            cal.time = sdf.parse(fechaIso) ?: Calendar.getInstance().time
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal
        }

        fun calcularDiasEntre(inicioIso: String, finIso: String): Long {
            val c1 = parsearFechaIso(inicioIso)
            val c2 = parsearFechaIso(finIso)
            val diffMillis = c2.timeInMillis - c1.timeInMillis
            return TimeUnit.MILLISECONDS.toDays(diffMillis)
        }

        private fun generarEtiquetas14Dias(hoyIso: String): List<String> {
            val cal = parsearFechaIso(hoyIso)
            cal.add(Calendar.DAY_OF_YEAR, -8)
            val lista = mutableListOf<String>()
            repeat(14) {
                val letra = when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "L"
                    Calendar.TUESDAY -> "M"
                    Calendar.WEDNESDAY -> "X"
                    Calendar.THURSDAY -> "J"
                    Calendar.FRIDAY -> "V"
                    Calendar.SATURDAY -> "S"
                    Calendar.SUNDAY -> "D"
                    else -> "D"
                }
                lista.add(letra)
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return lista
        }
    }
}