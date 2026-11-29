package com.udistrital.lumi.viewmodel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ReporteBienestarAnalisis(
    val totalRegistros: Int,
    val promedioNumerico: Float,
    val estadoPredominante: String,
    val conteoPorEstado: List<Pair<String, Int>>,
    val resumenEntornoVinculos: String,
    val tituloCambio: String,
    val detalleCambio: String,
    val tendenciaPositiva: Boolean?,
    val patronesDetectados: List<String>,
    val resumenEvolucion: String,
    val recomendaciones: List<String>
)

class CalendarioViewmodel : ViewModel() {

    private val calActual = Calendar.getInstance()

    var anioSeleccionado by mutableIntStateOf(calActual.get(Calendar.YEAR))
        private set

    var mesSeleccionado by mutableIntStateOf(calActual.get(Calendar.MONTH))
        private set

    var fechaSeleccionadaIso by mutableStateOf(HomeViewModel.obtenerFechaIsoHoy())
        private set

    var mensajeArchivo by mutableStateOf<String?>(null)
        private set

    var ultimoPdfUri by mutableStateOf<Uri?>(null)
        private set

    fun sincronizarFechaActual(hoyIso: String) {
        val cal = HomeViewModel.parsearFechaIso(hoyIso)
        anioSeleccionado = cal.get(Calendar.YEAR)
        mesSeleccionado = cal.get(Calendar.MONTH)
        fechaSeleccionadaIso = hoyIso
    }

    fun mesAnterior() {
        if (mesSeleccionado == 0) {
            mesSeleccionado = 11
            anioSeleccionado -= 1
        } else {
            mesSeleccionado -= 1
        }
    }

    fun mesSiguiente() {
        if (mesSeleccionado == 11) {
            mesSeleccionado = 0
            anioSeleccionado += 1
        } else {
            mesSeleccionado += 1
        }
    }

    fun seleccionarFecha(fechaIso: String) {
        fechaSeleccionadaIso = fechaIso
    }

    fun obtenerTituloMes(): String {
        val meses = listOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        return "${meses[mesSeleccionado]} $anioSeleccionado"
    }

    fun etiquetaAnimo(animo: Int?): String = when (animo) {
        0 -> "Triste / Mal"
        1 -> "Estresado / Bajo"
        2 -> "Neutral"
        3 -> "Tranquilo / Bien"
        4 -> "Excelente / Genial"
        else -> "Sin registro"
    }

    fun analizarRegistros(
        historial: Map<String, Int>,
        historialDetallado: Map<String, RegistroCheckInDetallado>,
        diasRacha: Int,
        nombreUsuario: String
    ): ReporteBienestarAnalisis {
        val ordenados = historial.toSortedMap().toList()
        val total = ordenados.size

        if (total == 0) {
            return ReporteBienestarAnalisis(
                totalRegistros = 0,
                promedioNumerico = 0f,
                estadoPredominante = "Sin registros aún",
                conteoPorEstado = listOf(
                    "Excelente" to 0, "Tranquilo" to 0, "Neutral" to 0, "Estresado" to 0, "Triste" to 0
                ),
                resumenEntornoVinculos = "Aún no hay respuestas registradas sobre tu entorno, nivel de estrés o vínculos.",
                tituloCambio = "Sin historial suficiente",
                detalleCambio = "Completa tu primer check-in emocional hoy para iniciar el análisis de tu evolución.",
                tendenciaPositiva = null,
                patronesDetectados = listOf(
                    "Aún no hay suficientes días registrados para detectar patrones recurrentes."
                ),
                resumenEvolucion = "$nombreUsuario, todavía no tienes registros emocionales guardados. Cada check-in diario nos permitirá cruzar tu estado de ánimo con tu estrés y tus vínculos.",
                recomendaciones = listOf(
                    "Realiza tu primer registro completo desde la pantalla de Inicio.",
                    "Completa el ejercicio de atención plena en la Pausa Activa.",
                    "Escribe cómo te sientes hoy en tu Diario emocional."
                )
            )
        }

        // 1. ANALIZAR REGISTROS DEL USUARIO (ÁNIMO + PREGUNTAS DEL CHECK-IN)
        val valores = ordenados.map { it.second }
        val promedio = valores.average().toFloat()

        val cGenial = valores.count { it == 4 }
        val cBien = valores.count { it == 3 }
        val cNeutral = valores.count { it == 2 }
        val cBajo = valores.count { it == 1 }
        val cMal = valores.count { it == 0 }

        val conteos = listOf(
            "Excelente" to cGenial,
            "Tranquilo" to cBien,
            "Neutral" to cNeutral,
            "Estresado" to cBajo,
            "Triste" to cMal
        )
        val predominante = conteos.maxByOrNull { it.second }?.first ?: "Neutral"

        val detallesOrdenados = historialDetallado.toSortedMap().values.toList()
        val diasAltoEstres = detallesOrdenados.count { it.nivelEstres == "Sí, bastante" }
        val diasSoledad = detallesOrdenados.count { it.compania == "Me sentí solo" }
        val diasTensionFamilia = detallesOrdenados.count {
            it.relacionFamilia == "Hubo tensión" || it.relacionFamilia == "Me sentí incomprendido"
        }
        val pausasHechas = detallesOrdenados.count { it.pausaCompletada }

        val resumenEntorno = if (detallesOrdenados.isNotEmpty()) {
            "En ${detallesOrdenados.size} check-ins completos: $diasAltoEstres días con bastante estrés, " +
                    "$diasTensionFamilia con tensión familiar, $diasSoledad sintiéndote solo y $pausasHechas pausas activas completadas."
        } else {
            "Completa los 3 pasos del check-in para incluir el análisis de entorno, estrés y vínculos."
        }

        // 2. IDENTIFICAR CAMBIOS EN LOS REGISTROS
        val tituloCambio: String
        val detalleCambio: String
        val tendenciaPositiva: Boolean?

        if (total >= 2) {
            val mitad = (total / 2).coerceAtLeast(1)
            val recientes = valores.takeLast(mitad).average()
            val anteriores = valores.dropLast(mitad).average()
            val delta = recientes - anteriores
            val ultimo = valores.last()
            val penultimo = valores[valores.size - 2]

            when {
                delta <= -0.5 -> {
                    tituloCambio = "Descenso emocional reciente"
                    detalleCambio = "Tus registros recientes bajaron respecto a los anteriores (de ${String.format(Locale.US, "%.1f", anteriores)} a ${String.format(Locale.US, "%.1f", recientes)} / 4.0)."
                    tendenciaPositiva = false
                }
                delta >= 0.5 -> {
                    tituloCambio = "Mejoría progresiva"
                    detalleCambio = "Tu estado de ánimo muestra una subida positiva en los últimos días (de ${String.format(Locale.US, "%.1f", anteriores)} a ${String.format(Locale.US, "%.1f", recientes)} / 4.0)."
                    tendenciaPositiva = true
                }
                penultimo >= 3 && ultimo <= 1 -> {
                    tituloCambio = "Cambio brusco en el último día"
                    detalleCambio = "Venías sintiéndote ${etiquetaAnimo(penultimo).lowercase()} y en tu último registro bajaste a ${etiquetaAnimo(ultimo).lowercase()}."
                    tendenciaPositiva = false
                }
                else -> {
                    tituloCambio = "Comportamiento estable"
                    detalleCambio = "Tus registros se mantienen consistentes sin variaciones bruscas entre sesiones."
                    tendenciaPositiva = null
                }
            }
        } else {
            tituloCambio = "Primer registro completado"
            detalleCambio = "Registraste '${etiquetaAnimo(valores.first())}'. Sigue registrando mañana para comparar tu evolución."
            tendenciaPositiva = null
        }

        // 3. IDENTIFICAR POSIBLES PATRONES (CRUZANDO ÁNIMO + PREGUNTAS)
        val patrones = mutableListOf<String>()
        val ultimos3 = valores.takeLast(3)
        val diasTristesRecientes = ultimos3.count { it <= 1 }

        if (diasTristesRecientes >= 2) {
            patrones.add(
                "Notamos que en los últimos días has estado triste o estresado ($diasTristesRecientes de tus últimos ${ultimos3.size} registros)."
            )
        }

        // Cruce 1: Ánimo bajo + Alto estrés
        val bajoConEstres = detallesOrdenados.count { it.animo <= 1 && it.nivelEstres == "Sí, bastante" }
        if (bajoConEstres >= 1) {
            patrones.add(
                "En $bajoConEstres ${if (bajoConEstres == 1) "ocasión" else "ocasiones"} tu ánimo triste o bajo coincidió con haber reportado 'bastante estrés' en el check-in."
            )
        }

        // Cruce 2: Ánimo bajo + Soledad o tensión familiar
        val bajoConVinculosTensos = detallesOrdenados.count {
            it.animo <= 1 && (it.compania == "Me sentí solo" || it.relacionFamilia == "Hubo tensión" || it.relacionFamilia == "Me sentí incomprendido")
        }
        if (bajoConVinculosTensos >= 1) {
            patrones.add(
                "Tus bajones emocionales coinciden con días en los que te sentiste solo, incomprendido o hubo tensión con tu familia."
            )
        }

        // Cruce 3: Factor protector (compañía / cercanía + buen ánimo)
        val buenAnimoConApoyo = detallesOrdenados.count {
            it.animo >= 3 && (it.compania == "Sí, apoyado" || it.relacionFamilia == "Muy cercana")
        }
        if (buenAnimoConApoyo >= 1) {
            patrones.add(
                "Sentirte apoyado y mantener cercanía familiar coincide directamente con tus días de mayor bienestar emocional."
            )
        }

        if (diasRacha >= 3 && promedio >= 2.5f) {
            patrones.add(
                "Mantener tu racha activa ($diasRacha días seguidos) refuerza tu estabilidad emocional diaria."
            )
        }

        if (patrones.isEmpty()) {
            patrones.add(
                "Se observa un equilibrio emocional saludable con predominio de estados '$predominante'."
            )
        }

        // 4. GENERAR RESUMEN DE EVOLUCIÓN
        val resumen = buildString {
            append("Durante los $total días registrados, tu estado predominante ha sido '$predominante' ")
            append("con un bienestar promedio de ${String.format(Locale.US, "%.0f", (promedio / 4f) * 100f)}%. ")
            if (detallesOrdenados.isNotEmpty()) {
                val ultimoDet = detallesOrdenados.last()
                append("En tu último check-in reportaste relación familiar '${ultimoDet.relacionFamilia.lowercase()}', ")
                append("acompañamiento '${ultimoDet.compania.lowercase()}' y nivel de estrés '${ultimoDet.nivelEstres.lowercase()}'. ")
            }
            if (diasRacha > 0) {
                append("Mantienes una racha activa de $diasRacha ${if (diasRacha == 1) "día" else "días"}.")
            }
        }

        // 5. GENERAR RECOMENDACIONES DE APOYO PERSONALIZADAS
        val recomendaciones = mutableListOf<String>()
        if (diasAltoEstres >= 1 || diasTristesRecientes >= 2) {
            recomendaciones.add("Realiza la sesión de Respiración Guiada de 5 minutos para bajar el nivel de estrés acumulado.")
        }
        if (diasSoledad >= 1 || diasTensionFamilia >= 1) {
            recomendaciones.add("Busca un espacio tranquilo para conversar con alguien de confianza o expresar lo que sientes en tu Diario.")
        }
        if (detallesOrdenados.isNotEmpty() && pausasHechas < detallesOrdenados.size) {
            recomendaciones.add("Completa el juego de memoria en la Pausa Activa del check-in para entrenar tu enfoque y desconectarte unos minutos.")
        }
        if (recomendaciones.isEmpty()) {
            recomendaciones.add("¡Excelente ritmo! Continúa con tus check-ins diarios para conservar tu racha de $diasRacha días.")
            recomendaciones.add("Registra en tu Diario qué hábitos y vínculos te están ayudando a sentirte bien.")
        }

        return ReporteBienestarAnalisis(
            totalRegistros = total,
            promedioNumerico = promedio,
            estadoPredominante = predominante,
            conteoPorEstado = conteos,
            resumenEntornoVinculos = resumenEntorno,
            tituloCambio = tituloCambio,
            detalleCambio = detalleCambio,
            tendenciaPositiva = tendenciaPositiva,
            patronesDetectados = patrones,
            resumenEvolucion = resumen,
            recomendaciones = recomendaciones
        )
    }

    fun generarYGuardarPdf(
        context: Context,
        nombreUsuario: String,
        diasRacha: Int,
        analisis: ReporteBienestarAnalisis
    ): Uri? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintTitulo = Paint().apply {
            color = android.graphics.Color.rgb(33, 150, 130)
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintSubtitulo = Paint().apply {
            color = android.graphics.Color.rgb(45, 55, 72)
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintTexto = Paint().apply {
            color = android.graphics.Color.rgb(74, 85, 104)
            textSize = 11f
        }
        val paintGris = Paint().apply {
            color = android.graphics.Color.rgb(130, 140, 155)
            textSize = 10f
        }
        val paintLinea = Paint().apply {
            color = android.graphics.Color.rgb(215, 235, 230)
            strokeWidth = 2f
        }

        var y = 48f
        val margenX = 44f
        val anchoUtil = 507f

        canvas.drawText("LUMI • Reporte de Bienestar Emocional", margenX, y, paintTitulo)
        y += 18f
        val fechaGeneracion = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)
        canvas.drawText("Usuario: $nombreUsuario   |   Fecha: $fechaGeneracion   |   Racha activa: $diasRacha días", margenX, y, paintGris)
        y += 12f
        canvas.drawLine(margenX, y, margenX + anchoUtil, y, paintLinea)
        y += 22f

        // 1. Análisis de registros
        canvas.drawText("1. Análisis de Registros, Entorno y Vínculos", margenX, y, paintSubtitulo)
        y += 16f
        val bienestarPct = ((analisis.promedioNumerico / 4f) * 100f).toInt()
        canvas.drawText(
            "• Total registros: ${analisis.totalRegistros}   • Predomina: ${analisis.estadoPredominante}   • Bienestar: $bienestarPct%",
            margenX, y, paintTexto
        )
        y += 15f
        val distribucion = analisis.conteoPorEstado.joinToString("  |  ") { "${it.first}: ${it.second}" }
        canvas.drawText("• Estados: $distribucion", margenX, y, paintTexto)
        y += 15f
        y = dibujarTextoMultilinea(canvas, "• ${analisis.resumenEntornoVinculos}", margenX, y, anchoUtil, paintTexto)
        y += 14f

        // 2. Cambios identificados
        canvas.drawText("2. Identificación de Cambios", margenX, y, paintSubtitulo)
        y += 16f
        canvas.drawText("• ${analisis.tituloCambio}", margenX, y, paintTexto)
        y += 15f
        y = dibujarTextoMultilinea(canvas, analisis.detalleCambio, margenX + 10f, y, anchoUtil - 10f, paintTexto)
        y += 14f

        // 3. Posibles patrones
        canvas.drawText("3. Posibles Patrones Identificados", margenX, y, paintSubtitulo)
        y += 16f
        analisis.patronesDetectados.forEach { patron ->
            y = dibujarTextoMultilinea(canvas, "• $patron", margenX, y, anchoUtil, paintTexto)
            y += 4f
        }
        y += 10f

        // 4. Resumen de evolución
        canvas.drawText("4. Resumen de Evolución", margenX, y, paintSubtitulo)
        y += 16f
        y = dibujarTextoMultilinea(canvas, analisis.resumenEvolucion, margenX, y, anchoUtil, paintTexto)
        y += 14f

        // 5. Recomendaciones
        canvas.drawText("5. Recomendaciones de Apoyo", margenX, y, paintSubtitulo)
        y += 16f
        analisis.recomendaciones.forEach { rec ->
            y = dibujarTextoMultilinea(canvas, "• $rec", margenX, y, anchoUtil, paintTexto)
            y += 4f
        }

        pdfDocument.finishPage(page)

        val nombreArchivo = "Reporte_Lumi_${HomeViewModel.obtenerFechaIsoHoy()}.pdf"
        var uriGuardado: Uri? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nombreArchivo)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        pdfDocument.writeTo(out)
                    }
                    uriGuardado = uri
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, nombreArchivo)
                FileOutputStream(file).use { out ->
                    pdfDocument.writeTo(out)
                }
                uriGuardado = Uri.fromFile(file)
            }

            ultimoPdfUri = uriGuardado
            mensajeArchivo = "PDF guardado en Descargas ($nombreArchivo)"
        } catch (e: Exception) {
            mensajeArchivo = "No se pudo guardar el PDF: ${e.localizedMessage}"
        } finally {
            pdfDocument.close()
        }

        return uriGuardado
    }

    fun enviarReportePorCorreo(
        context: Context,
        nombreUsuario: String,
        diasRacha: Int,
        analisis: ReporteBienestarAnalisis
    ) {
        val pdfUri = ultimoPdfUri ?: generarYGuardarPdf(context, nombreUsuario, diasRacha, analisis)
        val correoDestino = FirebaseAuth.getInstance().currentUser?.email ?: ""

        val cuerpoCorreo = buildString {
            appendLine("Hola $nombreUsuario,")
            appendLine()
            appendLine("Este es tu reporte de evolución y bienestar emocional generado desde Lumi:")
            appendLine()
            appendLine("• Racha actual: $diasRacha días")
            appendLine("• Estado predominante: ${analisis.estadoPredominante}")
            appendLine("• Entorno y vínculos: ${analisis.resumenEntornoVinculos}")
            appendLine("• Cambio detectado: ${analisis.tituloCambio}")
            appendLine("• Patrón principal: ${analisis.patronesDetectados.firstOrNull() ?: ""}")
            appendLine()
            appendLine("Resumen: ${analisis.resumenEvolucion}")
            appendLine()
            appendLine("Adjunto encontrarás el documento completo en formato PDF.")
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            if (correoDestino.isNotBlank()) {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(correoDestino))
            }
            putExtra(Intent.EXTRA_SUBJECT, "Este es tu reporte de bienestar — Lumi")
            putExtra(Intent.EXTRA_TEXT, cuerpoCorreo)
            if (pdfUri != null) {
                putExtra(Intent.EXTRA_STREAM, pdfUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            context.startActivity(Intent.createChooser(intent, "Enviar reporte por correo"))
        } catch (e: Exception) {
            mensajeArchivo = "No se encontró una aplicación de correo instalada."
        }
    }

    private fun dibujarTextoMultilinea(
        canvas: Canvas,
        texto: String,
        x: Float,
        yInicial: Float,
        maxAncho: Float,
        paint: Paint
    ): Float {
        var y = yInicial
        val palabras = texto.split(" ")
        var lineaActual = ""

        for (palabra in palabras) {
            val prueba = if (lineaActual.isEmpty()) palabra else "$lineaActual $palabra"
            if (paint.measureText(prueba) <= maxAncho) {
                lineaActual = prueba
            } else {
                canvas.drawText(lineaActual, x, y, paint)
                y += 14f
                lineaActual = palabra
            }
        }
        if (lineaActual.isNotEmpty()) {
            canvas.drawText(lineaActual, x, y, paint)
            y += 14f
        }
        return y
    }
}