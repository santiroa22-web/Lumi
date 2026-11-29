package com.udistrital.lumi.viewmodel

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
    var rolUsuario by mutableStateOf("Estudiante • Cuenta Activa")
    var correoActual by mutableStateOf("")

    // Cambiar correo
    var nuevoCorreoInput by mutableStateOf("")
    var contrasenaCorreoInput by mutableStateOf("")
    var cargandoCorreo by mutableStateOf(false)
    var errorCorreo by mutableStateOf<String?>(null)
    var mensajeExitoCorreo by mutableStateOf<String?>(null)

    // Mis metas
    val metasSeleccionadas = mutableStateListOf("Manejo del estrés", "Relaciones")

    // Eliminar cuenta
    var contrasenaEliminarInput by mutableStateOf("")
    var entiendeConsecuencias by mutableStateOf(false)
    var cargandoEliminar by mutableStateOf(false)
    var errorEliminar by mutableStateOf<String?>(null)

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
            errorCorreo = "No hay una sesión activa."
            return
        }

        if (nuevoCorreo.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(nuevoCorreo).matches()) {
            errorCorreo = "Ingresa un correo electrónico válido."
            return
        }

        if (nuevoCorreo.equals(emailActual, ignoreCase = true)) {
            errorCorreo = "El nuevo correo debe ser diferente al actual."
            return
        }

        if (contrasenaCorreoInput.isBlank()) {
            errorCorreo = "Ingresa tu contraseña actual."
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
                        mensajeExitoCorreo = "Te enviamos un enlace de confirmación a $nuevoCorreo. Ábrelo para completar el cambio."
                    }
                    .addOnFailureListener { e ->
                        cargandoCorreo = false
                        errorCorreo = when (e) {
                            is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado en otra cuenta."
                            else -> "No se pudo actualizar el correo: ${e.localizedMessage}"
                        }
                    }
            }
            .addOnFailureListener {
                cargandoCorreo = false
                errorCorreo = "La contraseña actual es incorrecta."
            }
    }

    fun eliminarCuenta(onCuentaEliminada: () -> Unit) {
        val user = auth.currentUser
        val email = user?.email

        if (user == null || email.isNullOrBlank()) {
            errorEliminar = "No hay una sesión activa."
            return
        }

        if (!entiendeConsecuencias || contrasenaEliminarInput.isBlank()) {
            errorEliminar = "Ingresa tu contraseña y confirma las consecuencias."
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
                        errorEliminar = "No se pudo eliminar la cuenta: ${e.localizedMessage}"
                    }
            }
            .addOnFailureListener {
                cargandoEliminar = false
                errorEliminar = "La contraseña actual es incorrecta."
            }
    }

    fun cerrarSesion(onSesionCerrada: () -> Unit) {
        auth.signOut()
        onSesionCerrada()
    }
}