package com.udistrital.lumi.model

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.udistrital.lumi.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Exporta una [SesionConversacion] a un PDF en la carpeta de Descargas del
 * dispositivo. El formato imita al informe de bienestar del calendario para
 * mantener coherencia visual en el módulo de acompañamiento.
 *
 * Devuelve la [Uri] del archivo guardado o null si hubo algún error.
 */
object ExportadorConversacion {

    private const val ANCHO_PAGINA = 595
    private const val ALTO_PAGINA = 842
    private const val MARGEN_X = 44f
    private const val ANCHO_UTIL = 507f
    private const val LIMITE_INFERIOR = 790f

    fun exportar(context: Context, sesion: SesionConversacion, nombreUsuario: String): Uri? {
        val pdf = PdfDocument()
        var numeroPagina = 1
        var page = pdf.startPage(
            PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, numeroPagina).create()
        )
        var canvas: Canvas = page.canvas

        val paintTitulo = Paint().apply {
            color = android.graphics.Color.rgb(33, 150, 130)
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintMeta = Paint().apply {
            color = android.graphics.Color.rgb(130, 140, 155)
            textSize = 10f
        }
        val paintEtiquetaUsuario = Paint().apply {
            color = android.graphics.Color.rgb(45, 55, 72)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintEtiquetaLumi = Paint().apply {
            color = android.graphics.Color.rgb(33, 150, 130)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val paintMensaje = Paint().apply {
            color = android.graphics.Color.rgb(74, 85, 104)
            textSize = 11f
        }
        val paintLinea = Paint().apply {
            color = android.graphics.Color.rgb(215, 235, 230)
            strokeWidth = 2f
        }

        var y = 48f

        fun nuevaPagina() {
            pdf.finishPage(page)
            numeroPagina++
            page = pdf.startPage(
                PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, numeroPagina).create()
            )
            canvas = page.canvas
            y = 48f
        }

        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        canvas.drawText(
            context.getString(R.string.pdf_conv_titulo, formatoFecha.format(Date(sesion.fechaInicio))),
            MARGEN_X, y, paintTitulo
        )
        y += 18f
        canvas.drawText(
            context.getString(
                R.string.pdf_conv_meta,
                nombreUsuario,
                sesion.cantidadMensajesUsuario
            ),
            MARGEN_X, y, paintMeta
        )
        y += 12f
        canvas.drawLine(MARGEN_X, y, MARGEN_X + ANCHO_UTIL, y, paintLinea)
        y += 20f

        sesion.mensajes.forEach { mensaje ->
            if (mensaje.esError) return@forEach
            if (y > LIMITE_INFERIOR) nuevaPagina()

            val etiqueta = if (mensaje.esDeLumi) {
                context.getString(R.string.pdf_conv_lumi, mensaje.hora)
            } else {
                context.getString(R.string.pdf_conv_tu, mensaje.hora)
            }
            canvas.drawText(
                etiqueta,
                MARGEN_X,
                y,
                if (mensaje.esDeLumi) paintEtiquetaLumi else paintEtiquetaUsuario
            )
            y += 14f
            y = dibujarMultilinea(
                canvas = canvas,
                texto = mensaje.texto,
                x = MARGEN_X + 10f,
                yInicio = y,
                anchoMax = ANCHO_UTIL - 10f,
                paint = paintMensaje,
                saltoPagina = {
                    nuevaPagina()
                    canvas
                }
            )
            y += 10f
        }

        pdf.finishPage(page)

        val nombreArchivo = context.getString(
            R.string.pdf_conv_archivo,
            SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date(sesion.fechaInicio))
        )

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val valores = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nombreArchivo)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
                uri?.also {
                    resolver.openOutputStream(it)?.use { out -> pdf.writeTo(out) }
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                val archivo = File(dir, nombreArchivo)
                FileOutputStream(archivo).use { out -> pdf.writeTo(out) }
                Uri.fromFile(archivo)
            }
        } catch (_: Exception) {
            null
        } finally {
            pdf.close()
        }
    }

    private fun dibujarMultilinea(
        canvas: Canvas,
        texto: String,
        x: Float,
        yInicio: Float,
        anchoMax: Float,
        paint: Paint,
        saltoPagina: () -> Canvas
    ): Float {
        if (texto.isBlank()) return yInicio

        val palabras = texto.split(" ")
        val lineas = mutableListOf<String>()
        var actual = StringBuilder()
        palabras.forEach { palabra ->
            val tentativa = if (actual.isEmpty()) palabra else "$actual $palabra"
            if (paint.measureText(tentativa) <= anchoMax) {
                actual = StringBuilder(tentativa)
            } else {
                if (actual.isNotEmpty()) lineas.add(actual.toString())
                actual = StringBuilder(palabra)
            }
        }
        if (actual.isNotEmpty()) lineas.add(actual.toString())

        var y = yInicio
        var canvasActual = canvas
        lineas.forEach { linea ->
            if (y > LIMITE_INFERIOR) {
                canvasActual = saltoPagina()
                y = 48f
            }
            canvasActual.drawText(linea, x, y, paint)
            y += 14f
        }
        return y
    }
}
