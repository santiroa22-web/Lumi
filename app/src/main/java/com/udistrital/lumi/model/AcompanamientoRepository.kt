package com.udistrital.lumi.model

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistencia local (SharedPreferences, una por usuario de Firebase) del módulo
 * de acompañamiento. Sigue el mismo enfoque que la racha en HomeViewModel; cuando
 * exista la API REST se puede reemplazar sin tocar las pantallas.
 */
class AcompanamientoRepository(context: Context) {

    private val appContext = context.applicationContext

    private fun prefs() = appContext.getSharedPreferences(
        "lumi_acompanamiento_${FirebaseAuth.getInstance().currentUser?.uid ?: "invitado"}",
        Context.MODE_PRIVATE
    )

    // ---------- Solicitudes de acompañamiento ----------

    fun obtenerSolicitudes(): List<SolicitudAcompanamiento> {
        val raw = prefs().getString(CLAVE_SOLICITUDES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { solicitudDesdeJson(arr.getJSONObject(it)) }
                .sortedByDescending { it.fechaCreacion }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun guardarSolicitud(solicitud: SolicitudAcompanamiento) {
        val lista = obtenerSolicitudes().filterNot { it.id == solicitud.id } + solicitud
        val arr = JSONArray()
        lista.forEach { arr.put(solicitudAJson(it)) }
        prefs().edit().putString(CLAVE_SOLICITUDES, arr.toString()).apply()
    }

    private fun solicitudAJson(s: SolicitudAcompanamiento) = JSONObject()
        .put("id", s.id)
        .put("fechaCreacion", s.fechaCreacion)
        .put("motivo", s.motivo)
        .put("descripcion", s.descripcion)
        .put("modalidad", s.modalidad)
        .put("franjaHoraria", s.franjaHoraria)
        .put("telefonoContacto", s.telefonoContacto)
        .put("estado", s.estado.name)
        .put("autorizaHistorial", s.autorizaHistorial)

    private fun solicitudDesdeJson(o: JSONObject) = SolicitudAcompanamiento(
        id = o.getString("id"),
        fechaCreacion = o.getLong("fechaCreacion"),
        motivo = o.optString("motivo"),
        descripcion = o.optString("descripcion"),
        modalidad = o.optString("modalidad"),
        franjaHoraria = o.optString("franjaHoraria"),
        telefonoContacto = o.optString("telefonoContacto"),
        estado = runCatching { EstadoSolicitud.valueOf(o.optString("estado")) }
            .getOrDefault(EstadoSolicitud.PENDIENTE),
        autorizaHistorial = o.optBoolean("autorizaHistorial", false)
    )

    // ---------- Autorización de acceso al historial ----------

    fun obtenerAutorizacion(): AutorizacionHistorial {
        val p = prefs()
        return AutorizacionHistorial(
            autorizado = p.getBoolean(CLAVE_AUT_AUTORIZADO, false),
            incluyeConversaciones = p.getBoolean(CLAVE_AUT_CONVERSACIONES, true),
            incluyeCheckIns = p.getBoolean(CLAVE_AUT_CHECKINS, true),
            fechaActualizacion = p.getLong(CLAVE_AUT_FECHA, 0L).takeIf { it > 0L }
        )
    }

    fun guardarAutorizacion(autorizacion: AutorizacionHistorial) {
        prefs().edit()
            .putBoolean(CLAVE_AUT_AUTORIZADO, autorizacion.autorizado)
            .putBoolean(CLAVE_AUT_CONVERSACIONES, autorizacion.incluyeConversaciones)
            .putBoolean(CLAVE_AUT_CHECKINS, autorizacion.incluyeCheckIns)
            .putLong(CLAVE_AUT_FECHA, autorizacion.fechaActualizacion ?: 0L)
            .apply()
    }

    companion object {
        private const val CLAVE_SOLICITUDES = "solicitudes"
        private const val CLAVE_AUT_AUTORIZADO = "autorizacion_historial"
        private const val CLAVE_AUT_CONVERSACIONES = "autorizacion_conversaciones"
        private const val CLAVE_AUT_CHECKINS = "autorizacion_checkins"
        private const val CLAVE_AUT_FECHA = "autorizacion_fecha"
    }
}
