package com.udistrital.lumi.viewmodel

import kotlin.math.roundToInt
import com.udistrital.lumi.model.TextosDominio
import com.udistrital.lumi.model.TextoUi
import com.udistrital.lumi.R
import androidx.annotation.StringRes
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

// Todos los textos del análisis salen ya traducidos al idioma del teléfono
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

    var mensajeArchivo by mutableStateOf<TextoUi?>(null)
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

    // Mes y año en el idioma del teléfono ("Noviembre 2026" / "November 2026")
    fun obtenerTituloMes(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, anioSeleccionado)
            set(Calendar.MONTH, mesSeleccionado)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = Locale.getDefault()
        return SimpleDateFormat("LLLL yyyy", locale).format(cal.time)
            .replaceFirstChar { it.titlecase(locale) }
    }

    @StringRes
    fun etiquetaAnimo(animo: Int?): Int = when (animo) {
        0 -> R.string.cal_animo_triste
        1 -> R.string.cal_animo_estresado
        2 -> R.string.cal_animo_neutral
        3 -> R.string.cal_animo_tranquilo
        4 -> R.string.cal_animo_excelente
        else -> R.string.cal_animo_sin_registro
    }

    fun analizarRegistros(
        context: Context,
        historial: Map<String, Int>,
        historialDetallado: Map<String, RegistroCheckInDetallado>,
        diasRacha: Int,
        nombreUsuario: String
    ): ReporteBienestarAnalisis {
        val ordenados = historial.toSortedMap().toList()
        val total = ordenados.size

        // Ayudantes de traducción
        fun t(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)
        fun d(valor: String): String = TextosDominio.texto(context, valor)
        fun dias(n: Int): String = context.resources.getQuantityString(R.plurals.dias, n, n)
        fun dec(v: Double): String = String.format(Locale.getDefault(), "%.1f", v)
        val clavesEstado = listOf("Excelente", "Tranquilo", "Neutral", "Estresado", "Triste")

        if (total == 0) {
            return ReporteBienestarAnalisis(
                totalRegistros = 0,
                promedioNumerico = 0f,
                estadoPredominante = t(R.string.rep_sin_registros),
                conteoPorEstado = clavesEstado.map { d(it) to 0 },
                resumenEntornoVinculos = t(R.string.rep_entorno_vacio),
                tituloCambio = t(R.string.rep_sin_historial),
                detalleCambio = t(R.string.rep_sin_historial_det),
                tendenciaPositiva = null,
                patronesDetectados = listOf(t(R.string.rep_patron_vacio)),
                resumenEvolucion = t(R.string.rep_resumen_vacio, nombreUsuario),
                recomendaciones = listOf(
                    t(R.string.rep_rec_vacio_1),
                    t(R.string.rep_rec_vacio_2),
                    t(R.string.rep_rec_vacio_3)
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
        // El predominante se calcula con la clave y se muestra traducido
        val predominante = d(conteos.maxByOrNull { it.second }?.first ?: "Neutral")

        val detallesOrdenados = historialDetallado.toSortedMap().values.toList()
        val diasAltoEstres = detallesOrdenados.count { it.nivelEstres == "Sí, bastante" }
        val diasSoledad = detallesOrdenados.count { it.compania == "Me sentí solo" }
        val diasTensionFamilia = detallesOrdenados.count {
            it.relacionFamilia == "Hubo tensión" || it.relacionFamilia == "Me sentí incomprendido"
        }
        val pausasHechas = detallesOrdenados.count { it.pausaCompletada }

        val resumenEntorno = if (detallesOrdenados.isNotEmpty()) {
            t(R.string.rep_entorno, detallesOrdenados.size, diasAltoEstres, diasTensionFamilia, diasSoledad, pausasHechas)
        } else {
            t(R.string.rep_entorno_incompleto)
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
                    tituloCambio = t(R.string.rep_descenso)
                    detalleCambio = t(R.string.rep_descenso_det, dec(anteriores), dec(recientes))
                    tendenciaPositiva = false
                }
                delta >= 0.5 -> {
                    tituloCambio = t(R.string.rep_mejoria)
                    detalleCambio = t(R.string.rep_mejoria_det, dec(anteriores), dec(recientes))
                    tendenciaPositiva = true
                }
                penultimo >= 3 && ultimo <= 1 -> {
                    tituloCambio = t(R.string.rep_brusco)
                    detalleCambio = t(
                        R.string.rep_brusco_det,
                        t(etiquetaAnimo(penultimo)).lowercase(),
                        t(etiquetaAnimo(ultimo)).lowercase()
                    )
                    tendenciaPositiva = false
                }
                else -> {
                    tituloCambio = t(R.string.rep_estable)
                    detalleCambio = t(R.string.rep_estable_det)
                    tendenciaPositiva = null
                }
            }
        } else {
            tituloCambio = t(R.string.rep_primero)
            detalleCambio = t(R.string.rep_primero_det, t(etiquetaAnimo(valores.first())))
            tendenciaPositiva = null
        }

        // 3. IDENTIFICAR POSIBLES PATRONES (CRUZANDO ÁNIMO + PREGUNTAS)
        val patrones = mutableListOf<String>()
        val ultimos3 = valores.takeLast(3)
        val diasTristesRecientes = ultimos3.count { it <= 1 }

        if (diasTristesRecientes >= 2) {
            patrones.add(
                t(R.string.rep_patron_tristes, diasTristesRecientes, ultimos3.size)
            )
        }

        // Cruce 1: Ánimo bajo + Alto estrés
        val bajoConEstres = detallesOrdenados.count { it.animo <= 1 && it.nivelEstres == "Sí, bastante" }
        if (bajoConEstres >= 1) {
            patrones.add(
                context.resources.getQuantityString(R.plurals.rep_patron_estres, bajoConEstres, bajoConEstres)
            )
        }

        // Cruce 2: Ánimo bajo + Soledad o tensión familiar
        val bajoConVinculosTensos = detallesOrdenados.count {
            it.animo <= 1 && (it.compania == "Me sentí solo" || it.relacionFamilia == "Hubo tensión" || it.relacionFamilia == "Me sentí incomprendido")
        }
        if (bajoConVinculosTensos >= 1) {
            patrones.add(
                t(R.string.rep_patron_vinculos)
            )
        }

        // Cruce 3: Factor protector (compañía / cercanía + buen ánimo)
        val buenAnimoConApoyo = detallesOrdenados.count {
            it.animo >= 3 && (it.compania == "Sí, apoyado" || it.relacionFamilia == "Muy cercana")
        }
        if (buenAnimoConApoyo >= 1) {
            patrones.add(
                t(R.string.rep_patron_apoyo)
            )
        }

        if (diasRacha >= 3 && promedio >= 2.5f) {
            patrones.add(
                t(R.string.rep_patron_racha, dias(diasRacha))
            )
        }

        if (patrones.isEmpty()) {
            patrones.add(
                t(R.string.rep_patron_equilibrio, predominante)
            )
        }

        // 4. GENERAR RESUMEN DE EVOLUCIÓN
        val resumen = buildString {
            append(t(R.string.rep_resumen_base, total, predominante, ((promedio / 4f) * 100f).roundToInt()))
            if (detallesOrdenados.isNotEmpty()) {
                val ultimoDet = detallesOrdenados.last()
                append(
                    t(
                        R.string.rep_resumen_ultimo,
                        d(ultimoDet.relacionFamilia).lowercase(),
                        d(ultimoDet.compania).lowercase(),
                        d(ultimoDet.nivelEstres).lowercase()
                    )
                )
            }
            if (diasRacha > 0) {
                append(t(R.string.rep_resumen_racha, dias(diasRacha)))
            }
        }

        // 5. GENERAR RECOMENDACIONES DE APOYO PERSONALIZADAS
        val recomendaciones = mutableListOf<String>()
        if (diasAltoEstres >= 1 || diasTristesRecientes >= 2) {
            recomendaciones.add(t(R.string.rep_rec_respiracion))
        }
        if (diasSoledad >= 1 || diasTensionFamilia >= 1) {
            recomendaciones.add(t(R.string.rep_rec_conversar))
        }
        if (detallesOrdenados.isNotEmpty() && pausasHechas < detallesOrdenados.size) {
            recomendaciones.add(t(R.string.rep_rec_pausa))
        }
        if (recomendaciones.isEmpty()) {
            recomendaciones.add(t(R.string.rep_rec_excelente, dias(diasRacha)))
            recomendaciones.add(t(R.string.rep_rec_habitos))
        }

        return ReporteBienestarAnalisis(
            totalRegistros = total,
            promedioNumerico = promedio,
            estadoPredominante = predominante,
            conteoPorEstado = conteos.map { (clave, cantidad) -> d(clave) to cantidad },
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

        fun t(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)
        val textoDias = context.resources.getQuantityString(R.plurals.dias, diasRacha, diasRacha)

        canvas.drawText(t(R.string.pdf_titulo), margenX, y, paintTitulo)
        y += 18f
        val fechaGeneracion = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)
        canvas.drawText(t(R.string.pdf_encabezado, nombreUsuario, fechaGeneracion, textoDias), margenX, y, paintGris)
        y += 12f
        canvas.drawLine(margenX, y, margenX + anchoUtil, y, paintLinea)
        y += 22f

        // 1. Análisis de registros
        canvas.drawText(t(R.string.pdf_sec1), margenX, y, paintSubtitulo)
        y += 16f
        val bienestarPct = ((analisis.promedioNumerico / 4f) * 100f).toInt()
        canvas.drawText(
            t(R.string.pdf_resumen_registros, analisis.totalRegistros, analisis.estadoPredominante, bienestarPct),
            margenX, y, paintTexto
        )
        y += 15f
        val distribucion = analisis.conteoPorEstado.joinToString("  |  ") { "${it.first}: ${it.second}" }
        canvas.drawText(t(R.string.pdf_estados, distribucion), margenX, y, paintTexto)
        y += 15f
        y = dibujarTextoMultilinea(canvas, "• ${analisis.resumenEntornoVinculos}", margenX, y, anchoUtil, paintTexto)
        y += 14f

        // 2. Cambios identificados
        canvas.drawText(t(R.string.pdf_sec2), margenX, y, paintSubtitulo)
        y += 16f
        canvas.drawText("• ${analisis.tituloCambio}", margenX, y, paintTexto)
        y += 15f
        y = dibujarTextoMultilinea(canvas, analisis.detalleCambio, margenX + 10f, y, anchoUtil - 10f, paintTexto)
        y += 14f

        // 3. Posibles patrones
        canvas.drawText(t(R.string.pdf_sec3), margenX, y, paintSubtitulo)
        y += 16f
        analisis.patronesDetectados.forEach { patron ->
            y = dibujarTextoMultilinea(canvas, "• $patron", margenX, y, anchoUtil, paintTexto)
            y += 4f
        }
        y += 10f

        // 4. Resumen de evolución
        canvas.drawText(t(R.string.pdf_sec4), margenX, y, paintSubtitulo)
        y += 16f
        y = dibujarTextoMultilinea(canvas, analisis.resumenEvolucion, margenX, y, anchoUtil, paintTexto)
        y += 14f

        // 5. Recomendaciones
        canvas.drawText(t(R.string.pdf_sec5), margenX, y, paintSubtitulo)
        y += 16f
        analisis.recomendaciones.forEach { rec ->
            y = dibujarTextoMultilinea(canvas, "• $rec", margenX, y, anchoUtil, paintTexto)
            y += 4f
        }

        pdfDocument.finishPage(page)

        val nombreArchivo = t(R.string.pdf_nombre_archivo, HomeViewModel.obtenerFechaIsoHoy())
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
            mensajeArchivo = TextoUi.de(R.string.pdf_guardado, nombreArchivo)
        } catch (e: Exception) {
            mensajeArchivo = TextoUi.de(R.string.pdf_error, e.localizedMessage ?: "")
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
            appendLine(context.getString(R.string.correo_hola, nombreUsuario))
            appendLine()
            appendLine(context.getString(R.string.correo_intro))
            appendLine()
            appendLine(
                context.getString(
                    R.string.correo_racha,
                    context.resources.getQuantityString(R.plurals.dias, diasRacha, diasRacha)
                )
            )
            appendLine(context.getString(R.string.correo_predominante, analisis.estadoPredominante))
            appendLine(context.getString(R.string.correo_entorno, analisis.resumenEntornoVinculos))
            appendLine(context.getString(R.string.correo_cambio, analisis.tituloCambio))
            appendLine(context.getString(R.string.correo_patron, analisis.patronesDetectados.firstOrNull() ?: ""))
            appendLine()
            appendLine(context.getString(R.string.correo_resumen, analisis.resumenEvolucion))
            appendLine()
            appendLine(context.getString(R.string.correo_adjunto))
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            if (correoDestino.isNotBlank()) {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(correoDestino))
            }
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.correo_asunto))
            putExtra(Intent.EXTRA_TEXT, cuerpoCorreo)
            if (pdfUri != null) {
                putExtra(Intent.EXTRA_STREAM, pdfUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.correo_chooser)))
        } catch (e: Exception) {
            mensajeArchivo = TextoUi.de(R.string.correo_sin_app)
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