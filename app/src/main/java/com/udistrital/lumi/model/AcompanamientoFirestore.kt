package com.udistrital.lumi.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Persistencia en Cloud Firestore del módulo de acompañamiento.
 *
 * Estructura en Firestore:
 *   users/{uid}/solicitudes/{solicitudId}
 *   users/{uid}/autorizacion/actual
 *
 * Todas las funciones son `suspend` y seguras para llamarse desde
 * `viewModelScope`. Nunca lanzan excepciones: devuelven `false` / `null`
 * cuando algo falla (sin conexión, sin sesión, permiso denegado), para
 * que el repositorio local siga siendo el respaldo.
 */
object AcompanamientoFirestore {

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private fun uid(): String? = auth.currentUser?.uid

    // =====================================================================
    // SOLICITUDES DE ACOMPAÑAMIENTO
    // =====================================================================

    /** Guarda o actualiza una solicitud en la nube. */
    suspend fun guardarSolicitud(solicitud: SolicitudAcompanamiento): Boolean {
        val u = uid() ?: return false
        return try {
            db.collection("users").document(u)
                .collection("solicitudes")
                .document(solicitud.id)
                .set(solicitudAMapa(solicitud))
                .await()
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Devuelve todas las solicitudes del usuario ordenadas por fecha (recientes primero). */
    suspend fun obtenerSolicitudes(): List<SolicitudAcompanamiento> {
        val u = uid() ?: return emptyList()
        return try {
            val snap = db.collection("users").document(u)
                .collection("solicitudes")
                .get()
                .await()
            snap.documents
                .mapNotNull { doc -> solicitudDesdeMapa(doc.id, doc.data) }
                .sortedByDescending { it.fechaCreacion }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun solicitudAMapa(s: SolicitudAcompanamiento): Map<String, Any?> = mapOf(
        "fechaCreacion" to s.fechaCreacion,
        "motivo" to s.motivo,
        "descripcion" to s.descripcion,
        "modalidad" to s.modalidad,
        "franjaHoraria" to s.franjaHoraria,
        "telefonoContacto" to s.telefonoContacto,
        "estado" to s.estado.name,
        "autorizaHistorial" to s.autorizaHistorial
    )

    private fun solicitudDesdeMapa(id: String, data: Map<String, Any?>?): SolicitudAcompanamiento? {
        if (data == null) return null
        return SolicitudAcompanamiento(
            id = id,
            fechaCreacion = (data["fechaCreacion"] as? Long) ?: 0L,
            motivo = data["motivo"] as? String ?: "",
            descripcion = data["descripcion"] as? String ?: "",
            modalidad = data["modalidad"] as? String ?: "",
            franjaHoraria = data["franjaHoraria"] as? String ?: "",
            telefonoContacto = data["telefonoContacto"] as? String ?: "",
            estado = runCatching {
                EstadoSolicitud.valueOf(data["estado"] as? String ?: "PENDIENTE")
            }.getOrDefault(EstadoSolicitud.PENDIENTE),
            autorizaHistorial = (data["autorizaHistorial"] as? Boolean) ?: false
        )
    }

    // =====================================================================
    // AUTORIZACIÓN DE ACCESO AL HISTORIAL
    // =====================================================================

    /** Guarda el consentimiento actual (sólo existe un documento "actual" por usuario). */
    suspend fun guardarAutorizacion(a: AutorizacionHistorial): Boolean {
        val u = uid() ?: return false
        return try {
            val datos = mapOf(
                "autorizado" to a.autorizado,
                "incluyeConversaciones" to a.incluyeConversaciones,
                "incluyeCheckIns" to a.incluyeCheckIns,
                "fechaActualizacion" to a.fechaActualizacion
            )
            db.collection("users").document(u)
                .collection("autorizacion")
                .document("actual")
                .set(datos)
                .await()
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Lee el consentimiento guardado. Devuelve null si no hay nada o si falla. */
    suspend fun obtenerAutorizacion(): AutorizacionHistorial? {
        val u = uid() ?: return null
        return try {
            val doc = db.collection("users").document(u)
                .collection("autorizacion")
                .document("actual")
                .get()
                .await()
            if (!doc.exists()) return null
            AutorizacionHistorial(
                autorizado = doc.getBoolean("autorizado") ?: false,
                incluyeConversaciones = doc.getBoolean("incluyeConversaciones") ?: true,
                incluyeCheckIns = doc.getBoolean("incluyeCheckIns") ?: true,
                fechaActualizacion = doc.getLong("fechaActualizacion")
            )
        } catch (_: Exception) {
            null
        }
    }
}
