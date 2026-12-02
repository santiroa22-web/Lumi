package com.udistrital.lumi.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Datos del perfil del usuario persistidos en Firestore.
 *
 * Se guarda una única entrada por usuario en:
 *   users/{uid}/perfil/datos
 */
data class PerfilUsuario(
    val nombre: String = "",
    val metaDiaria: String = "",
    val metasSeleccionadas: List<String> = emptyList(),
    val fechaRegistro: Long = 0L,
    val fechaUltimaActualizacion: Long = 0L
) {
    /** True cuando nunca se ha guardado nada en la nube para este usuario. */
    val estaVacio: Boolean
        get() = nombre.isBlank() &&
            metaDiaria.isBlank() &&
            metasSeleccionadas.isEmpty() &&
            fechaRegistro == 0L
}

/**
 * Lectura y escritura del perfil en Cloud Firestore.
 * Todas las funciones son `suspend` y seguras: devuelven false / null
 * cuando no hay sesión, no hay internet o la escritura es rechazada.
 */
object PerfilFirestore {

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private fun uid(): String? = auth.currentUser?.uid

    /** Crea o actualiza el documento con los datos del perfil. */
    suspend fun guardar(perfil: PerfilUsuario): Boolean {
        val u = uid() ?: return false
        return try {
            val datos = mapOf(
                "nombre" to perfil.nombre,
                "metaDiaria" to perfil.metaDiaria,
                "metasSeleccionadas" to perfil.metasSeleccionadas,
                "fechaRegistro" to perfil.fechaRegistro,
                "fechaUltimaActualizacion" to System.currentTimeMillis()
            )
            db.collection("users").document(u)
                .collection("perfil")
                .document("datos")
                .set(datos)
                .await()
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Lee el perfil guardado. Devuelve null si no existe o si falla la conexión. */
    @Suppress("UNCHECKED_CAST")
    suspend fun obtener(): PerfilUsuario? {
        val u = uid() ?: return null
        return try {
            val doc = db.collection("users").document(u)
                .collection("perfil")
                .document("datos")
                .get()
                .await()
            if (!doc.exists()) return null
            PerfilUsuario(
                nombre = doc.getString("nombre").orEmpty(),
                metaDiaria = doc.getString("metaDiaria").orEmpty(),
                metasSeleccionadas = (doc.get("metasSeleccionadas") as? List<String>).orEmpty(),
                fechaRegistro = doc.getLong("fechaRegistro") ?: 0L,
                fechaUltimaActualizacion = doc.getLong("fechaUltimaActualizacion") ?: 0L
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Si el perfil del usuario no existe aún en Firestore, lo crea con los
     * datos iniciales. Útil tras el primer login con un nuevo usuario.
     */
    suspend fun inicializarSiHaceFalta(nombre: String): Boolean {
        val actual = obtener()
        if (actual != null) return false
        val perfil = PerfilUsuario(
            nombre = nombre,
            metaDiaria = "",
            metasSeleccionadas = emptyList(),
            fechaRegistro = System.currentTimeMillis()
        )
        return guardar(perfil)
    }

    /** Actualiza únicamente el nombre del usuario. */
    suspend fun actualizarNombre(nombre: String): Boolean {
        val u = uid() ?: return false
        return try {
            db.collection("users").document(u)
                .collection("perfil")
                .document("datos")
                .update(
                    mapOf(
                        "nombre" to nombre,
                        "fechaUltimaActualizacion" to System.currentTimeMillis()
                    )
                )
                .await()
            true
        } catch (_: Exception) {
            false
        }
    }
}
