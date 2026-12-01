package com.udistrital.lumi.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.udistrital.lumi.model.AcompanamientoRepository
import com.udistrital.lumi.model.SolicitudAcompanamiento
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
            mensajeError = "Elige el motivo, la modalidad y la franja horaria."
            return
        }
        val solicitud = SolicitudAcompanamiento(
            id = UUID.randomUUID().toString(),
            fechaCreacion = System.currentTimeMillis(),
            motivo = motivo!!,
            descripcion = descripcion.trim(),
            modalidad = modalidad!!,
            franjaHoraria = franjaHoraria!!,
            telefonoContacto = telefonoContacto.trim()
        )
        repositorio.guardarSolicitud(solicitud)
        solicitudEnviada = solicitud
    }
}
