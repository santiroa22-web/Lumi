package com.udistrital.lumi.viewmodel

import com.udistrital.lumi.model.TextosDominio
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.udistrital.lumi.R
import com.udistrital.lumi.model.AcompanamientoFirestore
import com.udistrital.lumi.model.AcompanamientoRepository
import com.udistrital.lumi.model.AutorizacionHistorial
import com.udistrital.lumi.model.ExportadorConversacion
import com.udistrital.lumi.model.SesionConversacion
import com.udistrital.lumi.model.SolicitudAcompanamiento
import com.udistrital.lumi.model.notificaciones.NotificacionesLumi
import kotlinx.coroutines.launch
import java.util.UUID

class AcompanamientoViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = AcompanamientoRepository(application)

    // ---------- Formulario de solicitud ----------
    var motivo by mutableStateOf<String?>(null)
        private set
    var descripcion by mutableStateOf("")
        private set
    var modalidad by mutableStateOf<String?>(null)
        private set
    var franjaHoraria by mutableStateOf<String?>(null)
        private set
    var telefonoContacto by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Solicitud recién enviada (para mostrar la confirmación)
    var solicitudEnviada by mutableStateOf<SolicitudAcompanamiento?>(null)
        private set

    // ---------- Autorización de acceso al historial ----------
    var autorizacion by mutableStateOf(AutorizacionHistorial())
        private set

    // Opciones que el usuario está marcando antes de confirmar
    var compartirConversaciones by mutableStateOf(true)
        private set
    var compartirCheckIns by mutableStateOf(true)
        private set

    fun cargarAutorizacion() {
        autorizacion = repositorio.obtenerAutorizacion()
        compartirConversaciones = autorizacion.incluyeConversaciones
        compartirCheckIns = autorizacion.incluyeCheckIns
        // Refresca desde Firestore en segundo plano; si hay datos más recientes, actualiza.
        viewModelScope.launch {
            val remota = AcompanamientoFirestore.obtenerAutorizacion()
            if (remota != null) {
                autorizacion = remota
                compartirConversaciones = remota.incluyeConversaciones
                compartirCheckIns = remota.incluyeCheckIns
                repositorio.guardarAutorizacion(remota)
            }
        }
    }

    fun onCompartirConversacionesChange(valor: Boolean) { compartirConversaciones = valor }
    fun onCompartirCheckInsChange(valor: Boolean) { compartirCheckIns = valor }

    val puedeAutorizar: Boolean
        get() = compartirConversaciones || compartirCheckIns

    /** Otorga (o actualiza) el permiso para que el psicólogo consulte el historial. */
    fun autorizarAcceso() {
        if (!puedeAutorizar) return
        autorizacion = AutorizacionHistorial(
            autorizado = true,
            incluyeConversaciones = compartirConversaciones,
            incluyeCheckIns = compartirCheckIns,
            fechaActualizacion = System.currentTimeMillis()
        )
        repositorio.guardarAutorizacion(autorizacion)
        // Sincroniza con Firestore (silencioso: si falla, el guardado local ya sirvió)
        viewModelScope.launch { AcompanamientoFirestore.guardarAutorizacion(autorizacion) }
        NotificacionesLumi.autorizacionActualizada(getApplication<Application>(), autorizado = true)
    }

    /** Retira el permiso. El historial deja de estar disponible para el psicólogo. */
    fun revocarAcceso() {
        autorizacion = autorizacion.copy(
            autorizado = false,
            fechaActualizacion = System.currentTimeMillis()
        )
        repositorio.guardarAutorizacion(autorizacion)
        viewModelScope.launch { AcompanamientoFirestore.guardarAutorizacion(autorizacion) }
        NotificacionesLumi.autorizacionActualizada(getApplication<Application>(), autorizado = false)
    }

    val formularioValido: Boolean
        get() = motivo != null && modalidad != null && franjaHoraria != null

    fun reiniciarFormulario() {
        motivo = null
        descripcion = ""
        modalidad = null
        franjaHoraria = null
        telefonoContacto = ""
        mensajeError = null
        solicitudEnviada = null
        cargarAutorizacion()
    }

    fun onMotivoChange(valor: String) { motivo = valor; mensajeError = null }
    fun onDescripcionChange(valor: String) { if (valor.length <= 500) descripcion = valor }
    fun onModalidadChange(valor: String) { modalidad = valor; mensajeError = null }
    fun onFranjaChange(valor: String) { franjaHoraria = valor; mensajeError = null }
    fun onTelefonoChange(valor: String) {
        telefonoContacto = valor.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
    }

    fun enviarSolicitud() {
        if (!formularioValido) {
            mensajeError = getApplication<Application>().getString(R.string.acomp_error_campos)
            return
        }
        val solicitud = SolicitudAcompanamiento(
            id = UUID.randomUUID().toString(),
            fechaCreacion = System.currentTimeMillis(),
            motivo = motivo!!,
            descripcion = descripcion.trim(),
            modalidad = modalidad!!,
            franjaHoraria = franjaHoraria!!,
            telefonoContacto = telefonoContacto.trim(),
            autorizaHistorial = autorizacion.autorizado
        )
        repositorio.guardarSolicitud(solicitud)
        solicitudEnviada = solicitud
        // Sube la solicitud a Firestore en paralelo (no bloquea la UI).
        viewModelScope.launch { AcompanamientoFirestore.guardarSolicitud(solicitud) }
        NotificacionesLumi.solicitudEnviada(
            getApplication<Application>(),
            TextosDominio.texto(getApplication<Application>(), solicitud.modalidad).lowercase()
        )
    }

    // ---------- Historial de acompañamiento ----------
    var sesiones by mutableStateOf<List<SesionConversacion>>(emptyList())
        private set
    var solicitudes by mutableStateOf<List<SolicitudAcompanamiento>>(emptyList())
        private set

    /** Texto ingresado por el usuario para filtrar el historial. */
    var consultaBusqueda by mutableStateOf("")
        private set

    fun onBusquedaChange(valor: String) { consultaBusqueda = valor }
    fun limpiarBusqueda() { consultaBusqueda = "" }

    /** Conversaciones cuyo texto contiene la consulta (sin distinguir mayúsculas). */
    val sesionesFiltradas: List<SesionConversacion>
        get() {
            val q = consultaBusqueda.trim()
            if (q.isEmpty()) return sesiones
            return sesiones.filter { sesion ->
                sesion.mensajes.any { m -> !m.esError && m.texto.contains(q, ignoreCase = true) }
            }
        }

    /** Solicitudes cuyo motivo, descripción o modalidad contiene la consulta. */
    val solicitudesFiltradas: List<SolicitudAcompanamiento>
        get() {
            val q = consultaBusqueda.trim()
            if (q.isEmpty()) return solicitudes
            return solicitudes.filter { s ->
                s.motivo.contains(q, ignoreCase = true) ||
                    s.descripcion.contains(q, ignoreCase = true) ||
                    s.modalidad.contains(q, ignoreCase = true)
            }
        }

    /** Recarga conversaciones finalizadas, solicitudes y el estado del permiso. */
    fun cargarHistorial() {
        sesiones = repositorio.obtenerSesiones()
        solicitudes = repositorio.obtenerSolicitudes()
        cargarAutorizacion()
        // Trae las solicitudes más recientes desde Firestore (fuente de verdad en la nube).
        viewModelScope.launch {
            val remotas = AcompanamientoFirestore.obtenerSolicitudes()
            if (remotas.isNotEmpty()) {
                solicitudes = remotas
                remotas.forEach { repositorio.guardarSolicitud(it) }
            }
        }
    }

    fun obtenerSesion(id: String): SesionConversacion? =
        sesiones.firstOrNull { it.id == id } ?: repositorio.obtenerSesion(id)

    // ---------- Exportar una conversación como PDF ----------

    /** Resultado de la última exportación, para mostrar feedback en la UI. */
    var ultimoExportUri by mutableStateOf<Uri?>(null)
        private set
    var mensajeExport by mutableStateOf<String?>(null)
        private set

    /**
     * Genera un PDF con la conversación completa y lo guarda en Descargas.
     * Devuelve la [Uri] del archivo (o null si falló).
     */
    fun exportarSesion(sesion: SesionConversacion, nombreUsuario: String): Uri? {
        val app = getApplication<Application>()
        val uri = ExportadorConversacion.exportar(app, sesion, nombreUsuario)
        if (uri != null) {
            ultimoExportUri = uri
            mensajeExport = app.getString(R.string.hist_export_ok)
            NotificacionesLumi.conversacionExportada(app)
        } else {
            ultimoExportUri = null
            mensajeExport = app.getString(R.string.hist_export_error)
        }
        return uri
    }

    fun limpiarMensajeExport() {
        mensajeExport = null
    }

    // Va al final para que todas las propiedades de estado ya estén inicializadas
    init {
        cargarAutorizacion()
    }
}
