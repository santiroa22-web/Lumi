package com.udistrital.lumi.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udistrital.lumi.model.AutorizacionHistorial
import com.udistrital.lumi.model.OpcionesAcompanamiento
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.EncabezadoVolver
import com.udistrital.lumi.model.components.FondoPastelLumi
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.AcompanamientoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NaranjaAviso = Color(0xFFFFF1E6)
private val TextoAviso = Color(0xFFB4532A)

// =====================================================================
// SOLICITAR ACOMPAÑAMIENTO PSICOLÓGICO
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolicitarAcompanamientoScreen(
    viewModel: AcompanamientoViewModel,
    onBack: () -> Unit,
    onGestionarAutorizacion: () -> Unit = {}
) {
    FondoPastelLumi {
        val enviada = viewModel.solicitudEnviada
        if (enviada != null) {
            ConfirmacionSolicitud(
                fecha = formatearFechaHora(enviada.fechaCreacion),
                modalidad = enviada.modalidad,
                franja = enviada.franjaHoraria,
                autorizaHistorial = enviada.autorizaHistorial,
                onVolver = onBack
            )
            return@FondoPastelLumi
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp)
        ) {
            EncabezadoVolver(onVolver = onBack)

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Psychology, contentDescription = null, tint = VerdeLumi)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Solicitar acompañamiento psicológico",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                "Cuéntanos un poco y un psicólogo se pondrá en contacto contigo.",
                fontSize = 14.sp,
                color = TextoGris,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            AvisoEmergencia()

            TituloSeccion("¿Qué te gustaría trabajar?")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OpcionesAcompanamiento.motivos.forEach { opcion ->
                    ChipOpcion(
                        texto = opcion,
                        seleccionado = viewModel.motivo == opcion,
                        onClick = { viewModel.onMotivoChange(opcion) }
                    )
                }
            }

            TituloSeccion("Cuéntanos un poco más (opcional)")
            OutlinedTextField(
                value = viewModel.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                placeholder = { Text("¿Qué está pasando? Escribe solo lo que quieras compartir.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampo(),
                supportingText = { Text("${viewModel.descripcion.length}/500", fontSize = 11.sp) }
            )

            TituloSeccion("Modalidad")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcionesAcompanamiento.modalidades.forEach { opcion ->
                    ChipOpcion(
                        texto = opcion,
                        seleccionado = viewModel.modalidad == opcion,
                        onClick = { viewModel.onModalidadChange(opcion) }
                    )
                }
            }

            TituloSeccion("Horario preferido")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcionesAcompanamiento.franjas.forEach { opcion ->
                    ChipOpcion(
                        texto = opcion,
                        seleccionado = viewModel.franjaHoraria == opcion,
                        onClick = { viewModel.onFranjaChange(opcion) }
                    )
                }
            }

            TituloSeccion("Teléfono de contacto (opcional)")
            OutlinedTextField(
                value = viewModel.telefonoContacto,
                onValueChange = viewModel::onTelefonoChange,
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = TextoGris) },
                placeholder = { Text("Ej: 300 123 4567") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampo()
            )

            TituloSeccion("Acceso a tu historial")
            TarjetaEstadoAutorizacion(
                autorizacion = viewModel.autorizacion,
                onGestionar = onGestionarAutorizacion
            )

            viewModel.mensajeError?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            BotonPrincipal(
                texto = "Enviar solicitud",
                onClick = { viewModel.enviarSolicitud() },
                habilitado = viewModel.formularioValido
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ConfirmacionSolicitud(
    fecha: String,
    modalidad: String,
    franja: String,
    autorizaHistorial: Boolean,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = VerdeLumi,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("¡Solicitud enviada!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Recibimos tu solicitud el $fecha. Un psicólogo te contactará por $modalidad en la $franja.",
            fontSize = 14.sp,
            color = TextoGris,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Estado: Pendiente", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VerdeLumi)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            if (autorizaHistorial) "El psicólogo podrá consultar tu historial autorizado."
            else "No compartiste tu historial con el psicólogo.",
            fontSize = 12.sp,
            color = TextoGris,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        BotonPrincipal(texto = "Volver", onClick = onVolver, mostrarFlecha = false)
    }
}

@Composable
private fun AvisoEmergencia() {
    Surface(shape = RoundedCornerShape(14.dp), color = NaranjaAviso, modifier = Modifier.fillMaxWidth()) {
        Text(
            "Si estás en peligro o piensas en hacerte daño, no esperes: llama al 123 o a la línea de salud mental 192 opción 4.",
            fontSize = 12.sp,
            color = TextoAviso,
            lineHeight = 17.sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}

// =====================================================================
// AUTORIZAR ACCESO AL HISTORIAL
// =====================================================================

@Composable
fun AutorizarHistorialScreen(
    viewModel: AcompanamientoViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.cargarAutorizacion() }

    var confirmarRevocar by remember { mutableStateOf(false) }
    val autorizacion = viewModel.autorizacion

    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            EncabezadoVolver(onVolver = onBack)

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = VerdeLumi)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Autorizar acceso al historial",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                "Tú decides si el psicólogo que te acompañe puede ver tu historial para entender mejor tu proceso. Puedes cambiar esta decisión cuando quieras.",
                fontSize = 14.sp,
                color = TextoGris,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            TarjetaEstadoAutorizacion(autorizacion = autorizacion, onGestionar = null)

            TituloSeccion("¿Qué quieres compartir?")
            FilaInterruptor(
                titulo = "Conversaciones con Lumi",
                descripcion = "Los mensajes de las conversaciones que hayas finalizado.",
                activo = viewModel.compartirConversaciones,
                onCambio = viewModel::onCompartirConversacionesChange
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilaInterruptor(
                titulo = "Registros de ánimo",
                descripcion = "Tus check-ins diarios de ánimo, pausas y vínculos.",
                activo = viewModel.compartirCheckIns,
                onCambio = viewModel::onCompartirCheckInsChange
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Solo el psicólogo asignado a tu solicitud podrá ver esta información. Nunca se comparte con tu familia, tu colegio ni otras personas.",
                fontSize = 12.sp,
                color = TextoGris,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
            BotonPrincipal(
                texto = if (autorizacion.autorizado) "Actualizar autorización" else "Autorizar acceso",
                onClick = { viewModel.autorizarAcceso() },
                habilitado = viewModel.puedeAutorizar,
                mostrarFlecha = false
            )
            if (autorizacion.autorizado) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { confirmarRevocar = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Revocar autorización", color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (confirmarRevocar) {
        AlertDialog(
            onDismissRequest = { confirmarRevocar = false },
            title = { Text("¿Revocar autorización?") },
            text = { Text("El psicólogo dejará de tener acceso a tu historial.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.revocarAcceso()
                    confirmarRevocar = false
                }) { Text("Revocar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRevocar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
internal fun TarjetaEstadoAutorizacion(
    autorizacion: AutorizacionHistorial,
    onGestionar: (() -> Unit)?
) {
    val (icono, titulo) = if (autorizacion.autorizado) {
        Icons.Outlined.LockOpen to "Acceso autorizado"
    } else {
        Icons.Outlined.Lock to "Acceso no autorizado"
    }
    val detalle = when {
        !autorizacion.autorizado -> "Tu historial es privado."
        autorizacion.incluyeConversaciones && autorizacion.incluyeCheckIns ->
            "Compartes conversaciones y registros de ánimo."
        autorizacion.incluyeConversaciones -> "Compartes solo tus conversaciones con Lumi."
        else -> "Compartes solo tus registros de ánimo."
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icono,
                contentDescription = null,
                tint = if (autorizacion.autorizado) VerdeLumi else TextoGris
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextoOscuro)
                Text(detalle, fontSize = 12.sp, color = TextoGris)
                autorizacion.fechaActualizacion?.let {
                    Text("Actualizado: ${formatearFechaHora(it)}", fontSize = 11.sp, color = TextoGris)
                }
            }
            if (onGestionar != null) {
                TextButton(onClick = onGestionar) { Text("Gestionar", color = VerdeLumi) }
            }
        }
    }
}

@Composable
private fun FilaInterruptor(
    titulo: String,
    descripcion: String,
    activo: Boolean,
    onCambio: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.92f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextoOscuro)
                Text(descripcion, fontSize = 12.sp, color = TextoGris)
            }
            Switch(
                checked = activo,
                onCheckedChange = onCambio,
                colors = SwitchDefaults.colors(checkedTrackColor = VerdeLumi)
            )
        }
    }
}

// =====================================================================
// COMPONENTES COMUNES DEL MÓDULO
// =====================================================================

@Composable
internal fun TituloSeccion(texto: String) {
    Text(
        texto,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextoOscuro,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun ChipOpcion(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto, fontSize = 13.sp) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            selectedContainerColor = VerdeLumi,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = VerdeLumi,
    unfocusedBorderColor = Color(0xFFE0E0E0)
)

internal fun formatearFechaHora(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, hh:mm a", Locale.forLanguageTag("es-CO")).format(Date(millis))
