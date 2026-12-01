package com.udistrital.lumi.model

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.udistrital.lumi.R

/**
 * Algunos valores (ánimo, respuestas del check-in, opciones de acompañamiento, metas)
 * se guardan y se analizan con su texto en español, que funciona como clave estable.
 * Para mostrarlos se traducen al idioma del teléfono con este mapa; si un valor no está
 * en el mapa (por ejemplo, texto libre del usuario) se muestra tal cual.
 */
object TextosDominio {

    private val traducciones: Map<String, Int> = mapOf(
        "Excelente" to R.string.dom_excelente,
        "Tranquilo" to R.string.dom_tranquilo,
        "Neutral" to R.string.dom_neutral,
        "Estresado" to R.string.dom_estresado,
        "Triste" to R.string.dom_triste,
        "¿Cómo estuvo la relación con tu familia hoy?" to R.string.dom_preg_familia,
        "¿Te sentiste acompañado hoy?" to R.string.dom_preg_compania,
        "¿Hubo momentos de mucho estrés?" to R.string.dom_preg_estres,
        "Muy cercana" to R.string.dom_muy_cercana,
        "Tranquila" to R.string.dom_tranquila,
        "Hubo tensión" to R.string.dom_hubo_tension,
        "Me sentí incomprendido" to R.string.dom_incomprendido,
        "Sí, apoyado" to R.string.dom_si_apoyado,
        "Lo normal" to R.string.dom_lo_normal,
        "Me sentí solo" to R.string.dom_me_senti_solo,
        "No" to R.string.dom_no,
        "Un poco" to R.string.dom_un_poco,
        "Sí, bastante" to R.string.dom_si_bastante,
        "No registrada" to R.string.dom_no_registrada,
        "No registrado" to R.string.dom_no_registrado,
        "Ansiedad o estrés" to R.string.dom_motivo_ansiedad,
        "Estado de ánimo bajo" to R.string.dom_motivo_animo,
        "Relaciones familiares o de pareja" to R.string.dom_motivo_relaciones,
        "Estudios o trabajo" to R.string.dom_motivo_estudios,
        "Otro" to R.string.dom_otro,
        "Videollamada" to R.string.dom_videollamada,
        "Presencial" to R.string.dom_presencial,
        "Chat con psicólogo" to R.string.dom_chat_psicologo,
        "Mañana" to R.string.dom_manana,
        "Tarde" to R.string.dom_tarde,
        "Noche" to R.string.dom_noche,
        "Manejo del estrés" to R.string.dom_meta_estres,
        "Relaciones" to R.string.dom_meta_relaciones,
        "Motivación" to R.string.dom_meta_motivacion,
        "Sueño" to R.string.dom_meta_sueno
    )

    @Composable
    fun texto(valor: String): String =
        traducciones[valor]?.let { stringResource(it) } ?: valor

    fun texto(context: Context, valor: String): String =
        traducciones[valor]?.let { context.getString(it) } ?: valor
}
