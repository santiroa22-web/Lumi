package com.udistrital.lumi.viewmodel

import com.udistrital.lumi.R
import com.udistrital.lumi.model.TextoUi
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class PerfilViewmodel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var nombreUsuario by mutableStateOf("Usuario")
    val rolUsuario: TextoUi = TextoUi.de(R.string.perfil_rol)
    var correoActual by mutableStateOf("")

    // Cambiar correo
    var nuevoCorreoInput by mutableStateOf("")
    var contrasenaCorreoInput by mutableStateOf("")
    var cargandoCorreo by mutableStateOf(false)
    var errorCorreo by mutableStateOf<TextoUi?>(null)
    var mensajeExitoCorreo by mutableStateOf<TextoUi?>(null)

    // Mis metas
    val metasSeleccionadas = mutableStateListOf("Manejo del estrés", "Relaciones")

    // Eliminar cuenta
    var contrasenaEliminarInput by mutableStateOf("")
    var entiendeConsecuencias by mutableStateOf(false)
    var cargandoEliminar by mutableStateOf(false)
    var errorEliminar by mutableStateOf<TextoUi?>(null)

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            correoActual = user.email ?: ""
            nombreUsuario = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                        ?: "Usuario"
        }
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
    }

    fun toggleMeta(meta: String) {
        if (metasSeleccionadas.contains(meta)) {
            metasSeleccionadas.remove(meta)
        } else {
            metasSeleccionadas.add(meta)
        }
    }

    fun limpiarEstadoCorreo() {
        nuevoCorreoInput = ""
        contrasenaCorreoInput = ""
        errorCorreo = null
        mensajeExitoCorreo = null
        cargandoCorreo = false
    }

    fun actualizarCorreo() {
        val user = auth.currentUser
        val emailActual = user?.email
        val nuevoCorreo = nuevoCorreoInput.trim()

        if (user == null || emailActual.isNullOrBlank()) {
            errorCorreo = TextoUi.de(R.string.perfil_err_sesion)
            return
        }

        if (nuevoCorreo.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(nuevoCorreo).matches()) {
            errorCorreo = TextoUi.de(R.string.perfil_err_correo_valido)
            return
        }

        if (nuevoCorreo.equals(emailActual, ignoreCase = true)) {
            errorCorreo = TextoUi.de(R.string.perfil_err_correo_igual)
            return
        }

        if (contrasenaCorreoInput.isBlank()) {
            errorCorreo = TextoUi.de(R.string.perfil_err_contrasena_actual)
            return
        }

        cargandoCorreo = true
        errorCorreo = null
        mensajeExitoCorreo = null

        val credencial = EmailAuthProvider.getCredential(emailActual, contrasenaCorreoInput)

        user.reauthenticate(credencial)
            .addOnSuccessListener {
                user.verifyBeforeUpdateEmail(nuevoCorreo)
                    .addOnSuccessListener {
                        cargandoCorreo = false
                        correoActual = nuevoCorreo
                        nuevoCorreoInput = ""
                        contrasenaCorreoInput = ""
                        mensajeExitoCorreo = TextoUi.de(R.string.perfil_exito_correo, nuevoCorreo)
                    }
                    .addOnFailureListener { e ->
                        cargandoCorreo = false
                        errorCorreo = when (e) {
                            is FirebaseAuthUserCollisionException -> TextoUi.de(R.string.perfil_err_correo_registrado)
                            else -> TextoUi.de(R.string.perfil_err_actualizar, e.localizedMessage ?: "")
                        }
                    }
            }
            .addOnFailureListener {
                cargandoCorreo = false
                errorCorreo = TextoUi.de(R.string.perfil_err_contrasena_incorrecta)
            }
    }

    fun eliminarCuenta(onCuentaEliminada: () -> Unit) {
        val user = auth.currentUser
        val email = user?.email

        if (user == null || email.isNullOrBlank()) {
            errorEliminar = TextoUi.de(R.string.perfil_err_sesion)
            return
        }

        if (!entiendeConsecuencias || contrasenaEliminarInput.isBlank()) {
            errorEliminar = TextoUi.de(R.string.perfil_err_confirmar)
            return
        }

        cargandoEliminar = true
        errorEliminar = null

        val credencial = EmailAuthProvider.getCredential(email, contrasenaEliminarInput)

        user.reauthenticate(credencial)
            .addOnSuccessListener {
                user.delete()
                    .addOnSuccessListener {
                        cargandoEliminar = false
                        contrasenaEliminarInput = ""
                        entiendeConsecuencias = false
                        auth.signOut()
                        onCuentaEliminada()
                    }
                    .addOnFailureListener { e ->
                        cargandoEliminar = false
                        errorEliminar = TextoUi.de(R.string.perfil_err_eliminar, e.localizedMessage ?: "")
                    }
            }
            .addOnFailureListener {
                cargandoEliminar = false
                errorEliminar = TextoUi.de(R.string.perfil_err_contrasena_incorrecta)
            }
    }

    fun cerrarSesion(onSesionCerrada: () -> Unit) {
        auth.signOut()
        onSesionCerrada()
    }
}