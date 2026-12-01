package com.udistrital.lumi.model

// Modelos del módulo de acompañamiento: conversaciones con la IA (Lumi)
// y solicitudes de acompañamiento psicológico.

/**
 * Una conversación con Lumi. Empieza cuando el usuario pulsa "Iniciar conversación"
 * y termina cuando la finaliza. Las fechas se guardan en milisegundos (epoch).
 */
data class SesionConversacion(
    val id: String,
    val fechaInicio: Long,
    val fechaFin: Long? = null,
    val mensajes: List<MensajeChat> = emptyList()
) {
    val estaFinalizada: Boolean get() = fechaFin != null
    val cantidadMensajesUsuario: Int get() = mensajes.count { !it.esDeLumi }
}
