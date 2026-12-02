package com.udistrital.lumi.view

import com.udistrital.lumi.model.TextosDominio
import androidx.compose.ui.res.pluralStringResource
import com.udistrital.lumi.R
import androidx.compose.ui.res.stringResource
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.udistrital.lumi.model.AutorizacionHistorial
import com.udistrital.lumi.model.EstadoSolicitud
import com.udistrital.lumi.model.OpcionesAcompanamiento
import com.udistrital.lumi.model.SesionConversacion
import com.udistrital.lumi.model.SolicitudAcompanamiento
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.EncabezadoVolver
import com.udistrital.lumi.model.components.FondoPastelLumi
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.AcompanamientoViewModel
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
                stringResource(R.string.acomp_solicitar_titulo),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                stringResource(R.string.acomp_solicitar_sub),
                fontSize = 14.sp,
                color = TextoGris,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            AvisoEmergencia()

            TituloSeccion(stringResource(R.string.acomp_que_trabajar))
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

            TituloSeccion(stringResource(R.string.acomp_cuentanos))
            OutlinedTextField(
                value = viewModel.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                placeholder = { Text(stringResource(R.string.acomp_descripcion_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampo(),
                supportingText = { Text(stringResource(R.string.acomp_contador, viewModel.descripcion.length), fontSize = 11.sp) }
            )

            TituloSeccion(stringResource(R.string.acomp_modalidad))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcionesAcompanamiento.modalidades.forEach { opcion ->
                    ChipOpcion(
                        texto = opcion,
                        seleccionado = viewModel.modalidad == opcion,
                        onClick = { viewModel.onModalidadChange(opcion) }
                    )
                }
            }

            TituloSeccion(stringResource(R.string.acomp_horario))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OpcionesAcompanamiento.franjas.forEach { opcion ->
                    ChipOpcion(
                        texto = opcion,
                        seleccionado = viewModel.franjaHoraria == opcion,
                        onClick = { viewModel.onFranjaChange(opcion) }
                    )
                }
            }

            TituloSeccion(stringResource(R.string.acomp_telefono))
            OutlinedTextField(
                value = viewModel.telefonoContacto,
                onValueChange = viewModel::onTelefonoChange,
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = TextoGris) },
                placeholder = { Text(stringResource(R.string.acomp_telefono_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = coloresCampo()
            )

            TituloSeccion(stringResource(R.string.acomp_acceso_historial))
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
                texto = stringResource(R.string.acomp_enviar),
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
        Text(stringResource(R.string.acomp_enviada), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(
                R.string.acomp_recibimos,
                fecha,
                TextosDominio.texto(modalidad).lowercase(),
                TextosDominio.texto(franja).lowercase()
            ),
            fontSize = 14.sp,
            color = TextoGris,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(stringResource(R.string.acomp_estado_pendiente), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VerdeLumi)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            if (autorizaHistorial) stringResource(R.string.acomp_podra_consultar)
            else stringResource(R.string.acomp_no_compartiste),
            fontSize = 12.sp,
            color = TextoGris,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        BotonPrincipal(texto = stringResource(R.string.volver), onClick = onVolver, mostrarFlecha = false)
    }
}

@Composable
private fun AvisoEmergencia() {
    Surface(shape = RoundedCornerShape(14.dp), color = NaranjaAviso, modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.acomp_emergencia),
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
                stringResource(R.string.aut_titulo),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                stringResource(R.string.aut_descripcion),
                fontSize = 14.sp,
                color = TextoGris,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            TarjetaEstadoAutorizacion(autorizacion = autorizacion, onGestionar = null)

            TituloSeccion(stringResource(R.string.aut_que_compartir))
            FilaInterruptor(
                titulo = stringResource(R.string.aut_conversaciones),
                descripcion = stringResource(R.string.aut_conversaciones_desc),
                activo = viewModel.compartirConversaciones,
                onCambio = viewModel::onCompartirConversacionesChange
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilaInterruptor(
                titulo = stringResource(R.string.aut_registros),
                descripcion = stringResource(R.string.aut_registros_desc),
                activo = viewModel.compartirCheckIns,
                onCambio = viewModel::onCompartirCheckInsChange
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(R.string.aut_solo_psicologo),
                fontSize = 12.sp,
                color = TextoGris,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
            BotonPrincipal(
                texto = if (autorizacion.autorizado) stringResource(R.string.aut_actualizar) else stringResource(R.string.aut_autorizar),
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
                    Text(stringResource(R.string.aut_revocar), color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (confirmarRevocar) {
        AlertDialog(
            onDismissRequest = { confirmarRevocar = false },
            title = { Text(stringResource(R.string.aut_revocar_titulo)) },
            text = { Text(stringResource(R.string.aut_revocar_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.revocarAcceso()
                    confirmarRevocar = false
                }) { Text(stringResource(R.string.aut_revocar_boton), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRevocar = false }) { Text(stringResource(R.string.cancelar)) }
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
        Icons.Outlined.LockOpen to stringResource(R.string.aut_autorizado)
    } else {
        Icons.Outlined.Lock to stringResource(R.string.aut_no_autorizado)
    }
    val detalle = when {
        !autorizacion.autorizado -> stringResource(R.string.aut_privado)
        autorizacion.incluyeConversaciones && autorizacion.incluyeCheckIns ->
            stringResource(R.string.aut_comparte_ambos)
        autorizacion.incluyeConversaciones -> stringResource(R.string.aut_comparte_conversaciones)
        else -> stringResource(R.string.aut_comparte_registros)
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
                    Text(stringResource(R.string.aut_actualizado, formatearFechaHora(it)), fontSize = 11.sp, color = TextoGris)
                }
            }
            if (onGestionar != null) {
                TextButton(onClick = onGestionar) { Text(stringResource(R.string.aut_gestionar), color = VerdeLumi) }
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
// CONSULTAR HISTORIAL DE ACOMPAÑAMIENTO
// =====================================================================

@Composable
fun HistorialAcompanamientoScreen(
    viewModel: AcompanamientoViewModel,
    onBack: () -> Unit,
    onVerConversacion: (String) -> Unit,
    onIniciarConversacion: () -> Unit,
    onSolicitarAcompanamiento: () -> Unit,
    onGestionarAutorizacion: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.cargarHistorial() }

    var pestana by remember { mutableIntStateOf(0) }

    FondoPastelLumi {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                EncabezadoVolver(onVolver = onBack)
                Text(
                    stringResource(R.string.hist_titulo),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
                Text(
                    stringResource(R.string.hist_sub),
                    fontSize = 14.sp,
                    color = TextoGris,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )
                TarjetaEstadoAutorizacion(
                    autorizacion = viewModel.autorizacion,
                    onGestionar = onGestionarAutorizacion
                )
                Spacer(modifier = Modifier.height(12.dp))
                BuscadorHistorial(
                    consulta = viewModel.consultaBusqueda,
                    onCambio = viewModel::onBusquedaChange,
                    onLimpiar = viewModel::limpiarBusqueda
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            val sesionesVisibles = viewModel.sesionesFiltradas
            val solicitudesVisibles = viewModel.solicitudesFiltradas
            val hayFiltro = viewModel.consultaBusqueda.isNotBlank()

            TabRow(
                selectedTabIndex = pestana,
                containerColor = Color.Transparent,
                contentColor = VerdeLumi
            ) {
                Tab(
                    selected = pestana == 0,
                    onClick = { pestana = 0 },
                    text = { Text(stringResource(R.string.hist_tab_conversaciones, sesionesVisibles.size)) }
                )
                Tab(
                    selected = pestana == 1,
                    onClick = { pestana = 1 },
                    text = { Text(stringResource(R.string.hist_tab_solicitudes, solicitudesVisibles.size)) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (pestana == 0) {
                    when {
                        sesionesVisibles.isEmpty() && hayFiltro -> item {
                            EstadoVacioSimple(stringResource(R.string.hist_sin_coincidencias))
                        }
                        sesionesVisibles.isEmpty() -> item {
                            EstadoVacio(
                                texto = stringResource(R.string.hist_vacio_conversaciones),
                                accion = stringResource(R.string.chat_iniciar),
                                onAccion = onIniciarConversacion
                            )
                        }
                        else -> items(sesionesVisibles, key = { it.id }) { sesion ->
                            TarjetaSesion(sesion = sesion, onClick = { onVerConversacion(sesion.id) })
                        }
                    }
                } else {
                    when {
                        solicitudesVisibles.isEmpty() && hayFiltro -> item {
                            EstadoVacioSimple(stringResource(R.string.hist_sin_coincidencias))
                        }
                        solicitudesVisibles.isEmpty() -> item {
                            EstadoVacio(
                                texto = stringResource(R.string.hist_vacio_solicitudes),
                                accion = stringResource(R.string.hist_solicitar),
                                onAccion = onSolicitarAcompanamiento
                            )
                        }
                        else -> items(solicitudesVisibles, key = { it.id }) { solicitud ->
                            TarjetaSolicitud(solicitud)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaSesion(sesion: SesionConversacion, onClick: () -> Unit) {
    val minutos = (((sesion.fechaFin ?: sesion.fechaInicio) - sesion.fechaInicio) / 60_000L).coerceAtLeast(1L)
    val vistaPrevia = sesion.mensajes.firstOrNull { !it.esDeLumi }?.texto.orEmpty()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = VerdeLumi)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    formatearFechaHora(sesion.fechaInicio),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextoOscuro
                )
                Text(
                    stringResource(
                        R.string.resumen_conversacion,
                        pluralStringResource(R.plurals.mensajes_tuyos, sesion.cantidadMensajesUsuario, sesion.cantidadMensajesUsuario),
                        minutos.toInt()
                    ),
                    fontSize = 12.sp,
                    color = TextoGris
                )
                if (vistaPrevia.isNotBlank()) {
                    Text(
                        stringResource(R.string.hist_vista_previa, vistaPrevia),
                        fontSize = 12.sp,
                        color = TextoGris,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitud(solicitud: SolicitudAcompanamiento) {
    val (fondoEstado, textoEstado) = when (solicitud.estado) {
        EstadoSolicitud.PENDIENTE -> NaranjaAviso to TextoAviso
        EstadoSolicitud.ASIGNADA -> VerdeClaro to VerdeLumi
        EstadoSolicitud.CANCELADA -> Color(0xFFEDEDED) to TextoGris
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    TextosDominio.texto(solicitud.motivo),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextoOscuro,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(50), color = fondoEstado) {
                    Text(
                        stringResource(solicitud.estado.etiqueta),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textoEstado,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(formatearFechaHora(solicitud.fechaCreacion), fontSize = 12.sp, color = TextoGris)
            Text(
                stringResource(
                    R.string.hist_modalidad_franja,
                    TextosDominio.texto(solicitud.modalidad),
                    TextosDominio.texto(solicitud.franjaHoraria)
                ),
                fontSize = 12.sp,
                color = TextoGris
            )
            if (solicitud.descripcion.isNotBlank()) {
                Text(
                    solicitud.descripcion,
                    fontSize = 13.sp,
                    color = TextoOscuro,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Text(
                if (solicitud.autorizaHistorial) stringResource(R.string.hist_compartido)
                else stringResource(R.string.hist_no_compartido),
                fontSize = 11.sp,
                color = if (solicitud.autorizaHistorial) VerdeLumi else TextoGris,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun BuscadorHistorial(
    consulta: String,
    onCambio: (String) -> Unit,
    onLimpiar: () -> Unit
) {
    OutlinedTextField(
        value = consulta,
        onValueChange = onCambio,
        placeholder = { Text(stringResource(R.string.hist_buscar_placeholder), fontSize = 13.sp) },
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = TextoGris)
        },
        trailingIcon = {
            if (consulta.isNotEmpty()) {
                IconButton(onClick = onLimpiar) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.hist_buscar_limpiar),
                        tint = TextoGris
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = VerdeLumi,
            unfocusedBorderColor = Color(0xFFE0E0E0)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun EstadoVacioSimple(texto: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(texto, fontSize = 14.sp, color = TextoGris, textAlign = TextAlign.Center)
    }
}

@Composable
private fun EstadoVacio(texto: String, accion: String, onAccion: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(texto, fontSize = 14.sp, color = TextoGris, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        BotonPrincipal(texto = accion, onClick = onAccion, mostrarFlecha = false)
    }
}

@Composable
fun DetalleConversacionScreen(
    viewModel: AcompanamientoViewModel,
    sesionId: String,
    nombreUsuario: String,
    onBack: () -> Unit
) {
    val sesion = remember(sesionId) { viewModel.obtenerSesion(sesionId) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val mensajeExport = viewModel.mensajeExport
    val uriExport = viewModel.ultimoExportUri
    val textoAbrir = stringResource(R.string.hist_abrir)

    LaunchedEffect(mensajeExport, uriExport) {
        val msg = mensajeExport ?: return@LaunchedEffect
        val accion = if (uriExport != null) textoAbrir else null
        val resultado = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = accion,
            duration = SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed && uriExport != null) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uriExport, "application/pdf")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(intent)
            }
        }
        viewModel.limpiarMensajeExport()
    }

    FondoPastelLumi {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(padding)
            ) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    EncabezadoVolver(onVolver = onBack)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.hist_conversacion_titulo),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoOscuro
                            )
                            if (sesion != null) {
                                Text(
                                    stringResource(
                                        R.string.hist_rango,
                                        formatearFechaHora(sesion.fechaInicio),
                                        sesion.fechaFin?.let { formatearFechaHora(it) }
                                            ?: stringResource(R.string.hist_en_curso)
                                    ),
                                    fontSize = 12.sp,
                                    color = TextoGris,
                                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                                )
                            }
                        }
                        if (sesion != null && sesion.mensajes.isNotEmpty()) {
                            val etiquetaCompartir = stringResource(R.string.hist_compartir_pdf)
                            val asuntoCompartir = stringResource(R.string.hist_compartir_asunto)
                            val cuerpoCompartir = stringResource(R.string.hist_compartir_cuerpo)
                            val tituloChooser = stringResource(R.string.hist_compartir_titulo)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        scope.launch {
                                            val uri = viewModel.exportarSesion(sesion, nombreUsuario)
                                            if (uri != null) {
                                                val envio = Intent(Intent.ACTION_SEND).apply {
                                                    type = "application/pdf"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    putExtra(Intent.EXTRA_SUBJECT, asuntoCompartir)
                                                    putExtra(Intent.EXTRA_TEXT, cuerpoCompartir)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                runCatching {
                                                    context.startActivity(
                                                        Intent.createChooser(envio, tituloChooser)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = VerdeClaro,
                                        contentColor = VerdeLumi
                                    )
                                ) {
                                    Icon(
                                        Icons.Outlined.Share,
                                        contentDescription = etiquetaCompartir,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                FilledTonalButton(
                                    onClick = {
                                        scope.launch {
                                            viewModel.exportarSesion(sesion, nombreUsuario)
                                        }
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = VerdeClaro,
                                        contentColor = VerdeLumi
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.FileDownload,
                                        contentDescription = stringResource(R.string.hist_descargar_pdf),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        stringResource(R.string.hist_descargar_pdf),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (sesion == null) {
                    Text(
                        stringResource(R.string.hist_no_encontrada),
                        color = TextoGris,
                        modifier = Modifier.padding(24.dp)
                    )
                    return@Column
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sesion.mensajes) { mensaje -> BurbujaMensaje(mensaje) }
                }
            }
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
        label = { Text(TextosDominio.texto(texto), fontSize = 13.sp) },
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
    java.text.DateFormat.getDateTimeInstance(
        java.text.DateFormat.MEDIUM,
        java.text.DateFormat.SHORT,
        Locale.getDefault()
    ).format(Date(millis))
