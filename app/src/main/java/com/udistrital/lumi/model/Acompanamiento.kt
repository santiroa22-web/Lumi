package com.udistrital.lumi.model

import com.udistrital.lumi.R
import androidx.annotation.StringRes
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

/**
 * Solicitud de acompañamiento con un psicólogo. Mientras no exista el backend,
 * queda registrada localmente con estado PENDIENTE.
 */
data class SolicitudAcompanamiento(
    val id: String,
    val fechaCreacion: Long,
    val motivo: String,
    val descripcion: String,
    val modalidad: String,
    val franjaHoraria: String,
    val telefonoContacto: String,
    val estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE,
    // Copia del consentimiento vigente al momento de enviar la solicitud
    val autorizaHistorial: Boolean = false
)

enum class EstadoSolicitud(@StringRes val etiqueta: Int) {
    PENDIENTE(R.string.estado_pendiente),
    ASIGNADA(R.string.estado_asignada),
    CANCELADA(R.string.estado_cancelada)
}

// Valores guardados en español (clave estable); se traducen al mostrarse con TextosDominio
object OpcionesAcompanamiento {
    val motivos = listOf(
        "Ansiedad o estrés",
        "Estado de ánimo bajo",
        "Relaciones familiares o de pareja",
        "Estudios o trabajo",
        "Otro"
    )
    val modalidades = listOf("Videollamada", "Presencial", "Chat con psicólogo")
    val franjas = listOf("Mañana", "Tarde", "Noche")
}

/**
 * Consentimiento del usuario para que el psicólogo asignado pueda consultar
 * su historial. Se puede otorgar y revocar en cualquier momento.
 */
data class AutorizacionHistorial(
    val autorizado: Boolean = false,
    val incluyeConversaciones: Boolean = true,
    val incluyeCheckIns: Boolean = true,
    val fechaActualizacion: Long? = null
)
