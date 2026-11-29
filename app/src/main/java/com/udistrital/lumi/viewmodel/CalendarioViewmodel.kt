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
    val conteoPorEstado: List<Pair<String, Int>>, // Etiqueta -> cantidad
    val tituloCambio: String,
    val detalleCambio: String,
    val tendenciaPositiva: Boolean?, // true = sube, false = baja, null = estable
    val patronesDetectados: List<String>,
    val resumenEvolucion: String,
    val recomendaciones: List<String>
)

class CalendarioViewmodel : ViewModel() {

    private val calActual = Calendar.getInstance()

    var anioSeleccionado by mutableIntStateOf(calActual.get(Calendar.YEAR))
        private set

    var mesSeleccionado by mutableIntStateOf(calActual.get(Calendar.MONTH)) // 0..11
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
        0 -> "Mal / Triste"
        1 -> "Bajo"
        2 -> "Neutral"
        3 -> "Bien"
        4 -> "Genial"
        else -> "Sin registro"
    }

    // ------------------------------------------------------------------
    // MOTOR DE ANÁLISIS (5 REQUERIMIENTOS DEL MÓDULO)
    // ------------------------------------------------------------------
    fun analizarRegistros(
        historial: Map<String, Int>,
        diasRacha: Int,
        nombreUsuario: String
    ): ReporteBienestarAnalisis {
        val ordenados = historial.toSortedMap().toList() // Pair(fechaIso, 0..4)
        val total = ordenados.size

        if (total == 0) {
            return ReporteBienestarAnalisis(
                totalRegistros = 0,
                promedioNumerico = 0f,
                estadoPredominante = "Sin registros aún",
                conteoPorEstado = listOf(
                    "Genial" to 0, "Bien" to 0, "Neutral" to 0, "Bajo" to 0, "Mal" to 0
                ),
                tituloCambio = "Sin historial suficiente",
                detalleCambio = "Completa tu primer check-in emocional hoy para iniciar el análisis de tu evolución.",
                tendenciaPositiva = null,
                patronesDetectados = listOf(
                    "Aún no hay suficientes días registrados para detectar patrones recurrentes."
                ),
                resumenEvolucion = "$nombreUsuario, todavía no tienes registros emocionales guardados. Cada check-in diario nos permitirá identificar tus cambios y acompañarte mejor.",
                recomendaciones = listOf(
                    "Realiza tu primer registro emocional desde la pantalla de Inicio.",
                    "Dedica 3 minutos al ejercicio de respiración guiada para conectar contigo.",
                    "Escribe cómo te sientes hoy en tu Diario emocional."
                )
            )
        }

        // 1. ANALIZAR REGISTROS DEL USUARIO
        val valores = ordenados.map { it.second }
        val promedio = valores.average().toFloat()

        val cGenial = valores.count { it == 4 }
        val cBien = valores.count { it == 3 }
        val cNeutral = valores.count { it == 2 }
        val cBajo = valores.count { it == 1 }
        val cMal = valores.count { it == 0 }

        val conteos = listOf(
            "Genial" to cGenial,
            "Bien" to cBien,
            "Neutral" to cNeutral,
            "Bajo" to cBajo,
            "Mal" to cMal
        )
        val predominante = conteos.maxByOrNull { it.second }?.first ?: "Neutral"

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
                    detalleCambio = "Tus registros más recientes bajaron respecto a tus días anteriores (de ${String.format(Locale.US, "%.1f", anteriores)} a ${String.format(Locale.US, "%.1f", recientes)} / 4.0)."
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
            detalleCambio = "Registraste un estado '${etiquetaAnimo(valores.first())}'. Sigue registrando mañana para comparar tu evolución."
            tendenciaPositiva = null
        }

        // 3. IDENTIFICAR POSIBLES PATRONES
        val patrones = mutableListOf<String>()
        val ultimos3 = valores.takeLast(3)
        val diasTristesRecientes = ultimos3.count { it <= 1 }

        if (diasTristesRecientes >= 2) {
            patrones.add(
                "Notamos que en los últimos días has estado triste o con ánimo bajo ($diasTristesRecientes de tus últimos ${ultimos3.size} registros). Esto suele indicar cansancio acumulado o sobrecarga emocional."
            )
        }

        val totalTristes = cMal + cBajo
        if (total >= 3 && totalTristes.toFloat() / total >= 0.5f) {
            patrones.add(
                "Más de la mitad de tus registros ($totalTristes de $total) reflejan tristeza, desánimo o estrés."
            )
        }

        // Patrón por días entre semana vs fin de semana
        val tristesEntreSemana = ordenados.count { (fecha, animo) ->
            val dow = HomeViewModel.parsearFechaIso(fecha).get(Calendar.DAY_OF_WEEK)
            animo <= 1 && dow in Calendar.MONDAY..Calendar.FRIDAY
        }
        if (tristesEntreSemana >= 2) {
            patrones.add(
                "Tus bajones emocionales se concentran principalmente entre semana, posiblemente vinculados a tu carga académica o laboral."
            )
        }

        if (diasRacha >= 3 && promedio >= 2.5f) {
            patrones.add(
                "Mantener tu racha activa ($diasRacha días seguidos) coincide con una mayor estabilidad en tu estado de ánimo."
            )
        }

        if (patrones.isEmpty()) {
            patrones.add(
                "Se observa un equilibrio emocional saludable con predominio de estados '$predominante'."
            )
        }

        // 4. GENERAR RESUMEN DE EVOLUCIÓN
        val resumen = buildString {
            append("Durante los $total días registrados, tu estado emocional predominante ha sido '$predominante' ")
            append("con un bienestar promedio de ${String.format(Locale.US, "%.0f", (promedio / 4f) * 100f)}%. ")
            if (diasRacha > 0) {
                append("Actualmente mantienes una racha activa de $diasRacha ${if (diasRacha == 1) "día" else "días"}. ")
            }
            append(
                if (diasTristesRecientes >= 2) {
                    "Tu evolución reciente sugiere prestar especial atención al descanso y al autocuidado emocional."
                } else {
                    "Tu seguimiento constante demuestra compromiso con tu bienestar diario."
                }
            )
        }

        // 5. GENERAR RECOMENDACIONES DE APOYO
        val recomendaciones = if (diasTristesRecientes >= 2 || promedio < 2.0f) {
            listOf(
                "Realiza la sesión de Respiración Guiada de 5 minutos para reducir la tensión acumulada.",
                "Desahoga lo que estás sintiendo en tu Diario emocional o conversa con tu mascota Lumi.",
                "Prioriza dormir al menos 7 horas hoy y comparte cómo te sientes con alguien de confianza."
            )
        } else if (promedio < 3.0f) {
            listOf(
                "Toma pausas activas cortas entre tus actividades para evitar saturación mental.",
                "Registra en tu Diario al menos un logro pequeño del día para reforzar tu motivación.",
                "Mantén tu check-in diario para seguir detectando cambios a tiempo."
            )
        } else {
            listOf(
                "¡Sigue así! Mantén tu rutina diaria de registro para conservar tu racha de $diasRacha días.",
                "Aprovecha este buen momento emocional para fortalecer tus vínculos cercanos.",
                "Guarda en tu Diario qué hábitos te están ayudando a sentirte bien."
            )
        }

        return ReporteBienestarAnalisis(
            totalRegistros = total,
            promedioNumerico = promedio,
            estadoPredominante = predominante,
            conteoPorEstado = conteos,
            tituloCambio = tituloCambio,
            detalleCambio = detalleCambio,
            tendenciaPositiva = tendenciaPositiva,
            patronesDetectados = patrones,
            resumenEvolucion = resumen,
            recomendaciones = recomendaciones
        )
    }

    // ------------------------------------------------------------------
    // GENERACIÓN DE PDF EN DESCARGAS + ENVÍO POR CORREO
    // ------------------------------------------------------------------
    fun generarYGuardarPdf(
        context: Context,
        nombreUsuario: String,
        diasRacha: Int,
        analisis: ReporteBienestarAnalisis
    ): Uri? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintTitulo = Paint().apply {
            color = android.graphics.Color.rgb(33, 150, 130)
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintSubtitulo = Paint().apply {
            color = android.graphics.Color.rgb(45, 55, 72)
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintTexto = Paint().apply {
            color = android.graphics.Color.rgb(74, 85, 104)
            textSize = 11.5f
        }
        val paintGris = Paint().apply {
            color = android.graphics.Color.rgb(130, 140, 155)
            textSize = 10f
        }
        val paintLinea = Paint().apply {
            color = android.graphics.Color.rgb(215, 235, 230)
            strokeWidth = 2f
        }

        var y = 55f
        val margenX = 44f
        val anchoUtil = 507f

        // Encabezado
        canvas.drawText("LUMI • Reporte de Bienestar Emocional", margenX, y, paintTitulo)
        y += 20f
        val fechaGeneracion = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)
        canvas.drawText("Usuario: $nombreUsuario   |   Fecha: $fechaGeneracion   |   Racha activa: $diasRacha días", margenX, y, paintGris)
        y += 14f
        canvas.drawLine(margenX, y, margenX + anchoUtil, y, paintLinea)
        y += 26f

        // 1. Análisis de registros
        canvas.drawText("1. Análisis de Registros", margenX, y, paintSubtitulo)
        y += 18f
        val bienestarPct = ((analisis.promedioNumerico / 4f) * 100f).toInt()
        canvas.drawText(
            "• Total de registros: ${analisis.totalRegistros}   • Estado predominante: ${analisis.estadoPredominante}   • Bienestar promedio: $bienestarPct%",
            margenX, y, paintTexto
        )
        y += 16f
        val distribucion = analisis.conteoPorEstado.joinToString("  |  ") { "${it.first}: ${it.second}" }
        canvas.drawText("• Distribución: $distribucion", margenX, y, paintTexto)
        y += 26f

        // 2. Cambios identificados
        canvas.drawText("2. Identificación de Cambios", margenX, y, paintSubtitulo)
        y += 18f
        canvas.drawText("• ${analisis.tituloCambio}", margenX, y, paintTexto)
        y += 16f
        y = dibujarTextoMultilinea(canvas, analisis.detalleCambio, margenX + 10f, y, anchoUtil - 10f, paintTexto)
        y += 16f

        // 3. Posibles patrones
        canvas.drawText("3. Posibles Patrones Detectados", margenX, y, paintSubtitulo)
        y += 18f
        analisis.patronesDetectados.forEach { patron ->
            y = dibujarTextoMultilinea(canvas, "• $patron", margenX, y, anchoUtil, paintTexto)
            y += 6f
        }
        y += 12f

        // 4. Resumen de evolución
        canvas.drawText("4. Resumen de Evolución", margenX, y, paintSubtitulo)
        y += 18f
        y = dibujarTextoMultilinea(canvas, analisis.resumenEvolucion, margenX, y, anchoUtil, paintTexto)
        y += 18f

        // 5. Recomendaciones
        canvas.drawText("5. Recomendaciones de Apoyo", margenX, y, paintSubtitulo)
        y += 18f
        analisis.recomendaciones.forEach { rec ->
            y = dibujarTextoMultilinea(canvas, "• $rec", margenX, y, anchoUtil, paintTexto)
            y += 6f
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
                y += 15f
                lineaActual = palabra
            }
        }
        if (lineaActual.isNotEmpty()) {
            canvas.drawText(lineaActual, x, y, paint)
            y += 15f
        }
        return y
    }
}