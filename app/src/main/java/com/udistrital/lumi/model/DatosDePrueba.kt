package com.udistrital.lumi.model

// Datos quemados para mostrar las pantallas mientras no tenemos el backend.
// Cuando este la API REST (Node.js + PostgreSQL) estos datos se van a pedir al servidor.

data class DiaSemana(
    val nombre: String,
    val numero: Int,
    val animo: Int // 0 = mal, 1 = bajo, 2 = neutral, 3 = bien, 4 = genial, -1 = sin registro
)

data class MensajeChat(
    val texto: String,
    val esDeLumi: Boolean,
    val hora: String,
    // Mensaje de error local (no se envía a la IA ni se guarda en el historial)
    val esError: Boolean = false
)

object DatosDePrueba {

    const val NOMBRE_USUARIO = "Usuario"
    const val DIAS_RACHA = 5

    val semana = listOf(
        DiaSemana("LUN", 30, 3),
        DiaSemana("MAR", 31, 3),
        DiaSemana("MIÉ", 1, 2),
        DiaSemana("JUE", 2, 3),
        DiaSemana("VIE", 3, 0),
        DiaSemana("SÁB", 4, 3),
        DiaSemana("DOM", 5, -1)
    )

    val opcionesAnimo = listOf("Mal", "Bajo", "Neutral", "Bien", "Genial")

    val mensajesIniciales = listOf(
        MensajeChat("¡Hola! Estoy aquí para escucharte. ¿Cómo va tu día?", true, "10:00 AM"),
        MensajeChat("Me he sentido un poco abrumado con los estudios...", false, "10:02 AM")
    )

    // Respuestas de ejemplo de Lumi (luego vendran del backend)
    val respuestasLumi = listOf(
        "Gracias por contármelo. ¿Quieres que hagamos juntos un ejercicio de respiración?",
        "Es normal sentirse así a veces. ¿Qué crees que te ayudaría hoy?",
        "Te escucho. Recuerda que también puedes hablar con alguien de confianza."
    )
}
data class MetaBienestarOpcion(
    val titulo: String,
    val iconoNombre: String, // "estres", "relaciones", "motivacion", "sueno"
    val colorFondoHex: Long,
    val colorIconoHex: Long
)

val metasBienestarDisponibles = listOf(
    MetaBienestarOpcion("Manejo del estrés", "estres", 0xFFFFE8D6, 0xFFE07A5F),
    MetaBienestarOpcion("Relaciones", "relaciones", 0xFFFFE0E6, 0xFFE56B6F),
    MetaBienestarOpcion("Motivación", "motivacion", 0xFFDFF6F0, 0xFF15B89A),
    MetaBienestarOpcion("Sueño", "sueno", 0xFFE3E7FF, 0xFF6B7AE8)
)
