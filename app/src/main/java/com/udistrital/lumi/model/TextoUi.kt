package com.udistrital.lumi.model

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Texto que un ViewModel quiere mostrar sin depender del idioma: guarda el id del
 * recurso (y sus argumentos) y la vista lo resuelve con el idioma del teléfono.
 * Literal sirve para textos que ya vienen armados (por ejemplo, de Firebase o de la IA).
 */
sealed interface TextoUi {

    data class Recurso(@StringRes val id: Int, val args: List<Any> = emptyList()) : TextoUi
    data class Literal(val valor: String) : TextoUi
    data class Plural(@PluralsRes val id: Int, val cantidad: Int, val args: List<Any> = emptyList()) : TextoUi

    fun resolver(context: Context): String = when (this) {
        is Literal -> valor
        is Recurso -> {
            val argumentos = args.map { if (it is TextoUi) it.resolver(context) else it }
            if (argumentos.isEmpty()) context.getString(id)
            else context.getString(id, *argumentos.toTypedArray())
        }
        is Plural -> {
            val argumentos = args.map { if (it is TextoUi) it.resolver(context) else it }
            context.resources.getQuantityString(id, cantidad, *argumentos.toTypedArray())
        }
    }

    @Composable
    fun resolver(): String = resolver(LocalContext.current)

    companion object {
        fun de(@StringRes id: Int, vararg args: Any): TextoUi = Recurso(id, args.toList())
        fun plural(@PluralsRes id: Int, cantidad: Int, vararg args: Any): TextoUi =
            Plural(id, cantidad, args.toList())
    }
}
