package com.udistrital.lumi.view

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.lumi.R
import com.udistrital.lumi.model.MensajeChat
import com.udistrital.lumi.model.SesionConversacion
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.GrisFondo
import com.udistrital.lumi.model.theme.RojoSuave
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.model.theme.VerdeSuave
import com.udistrital.lumi.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    onBackClick: () -> Unit = {},
    onSolicitarAcompanamiento: () -> Unit = {},
    onVerHistorial: () -> Unit = {},
    viewModel: ChatViewModel = viewModel()
) {
    val estadoLista = rememberLazyListState()

    // Diálogo para finalizar: salirDespues = true cuando se pidió desde "Volver"
    var dialogoFinalizar by remember { mutableStateOf<Boolean?>(null) }

    val intentarSalir: () -> Unit = {
        if (viewModel.conversacionActiva && viewModel.tieneMensajesDelUsuario) {
            dialogoFinalizar = true
        } else {
            onBackClick()
        }
    }
    BackHandler(enabled = viewModel.conversacionActiva && viewModel.tieneMensajesDelUsuario) {
        dialogoFinalizar = true
    }

    // Cada vez que se agrega un mensaje O cambia el estado de carga, hace scroll al final
    LaunchedEffect(viewModel.mensajes.size, viewModel.estaCargando) {
        if (viewModel.conversacionActiva && (viewModel.mensajes.isNotEmpty() || viewModel.estaCargando)) {
            estadoLista.animateScrollToItem(viewModel.mensajes.size + if (viewModel.estaCargando) 0 else -1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisFondo)
            .imePadding()
    ) {
        // Barra superior
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = intentarSalir) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.volver))
                }
                Image(
                    painter = painterResource(id = R.drawable.lumi),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.lumi), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextoOscuro)
                    Text(
                        if (viewModel.conversacionActiva) stringResource(R.string.chat_en_conversacion) else stringResource(R.string.chat_espacio_seguro),
                        fontSize = 12.sp,
                        color = VerdeLumi
                    )
                }
                if (viewModel.conversacionActiva) {
                    TextButton(
                        onClick = { dialogoFinalizar = false },
                        enabled = !viewModel.estaCargando
                    ) {
                        Text(stringResource(R.string.chat_finalizar), color = RojoSuave, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    IconButton(onClick = { }) { Icon(Icons.Outlined.Info, contentDescription = stringResource(R.string.chat_info)) }
                }
                Box {
                    var menuAbierto by remember { mutableStateOf(false) }
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.chat_mas_opciones))
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.chat_solicitar)) },
                            leadingIcon = { Icon(Icons.Outlined.Psychology, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onSolicitarAcompanamiento()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.chat_ver_historial)) },
                            leadingIcon = { Icon(Icons.Outlined.History, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onVerHistorial()
                            }
                        )
                    }
                }
            }
        }

        if (!viewModel.conversacionActiva) {
            // Antes de iniciar: pantalla de bienvenida con el botón para iniciar la conversación con la IA
            PanelInicioConversacion(
                onIniciar = { viewModel.iniciarConversacion() },
                resumenAnterior = viewModel.ultimaSesionFinalizada,
                onVerHistorial = onVerHistorial,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Historial de chat
        LazyColumn(
            state = estadoLista,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.hoy_mayus), fontSize = 11.sp, color = TextoGris)
                }
            }
            items(viewModel.mensajes) { mensaje ->
                BurbujaMensaje(mensaje)
            }

            // Indicador visual cuando Lumi está procesando la respuesta con la API
            if (viewModel.estaCargando) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = VerdeSuave,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.chat_pensando),
                                fontSize = 13.sp,
                                color = TextoGris,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Campo para escribir
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = viewModel.textoNuevo,
                onValueChange = { viewModel.onTextoChange(it) },
                placeholder = { Text(stringResource(R.string.chat_placeholder), color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Outlined.EmojiEmotions, contentDescription = null, tint = TextoGris) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GrisFondo,
                    unfocusedContainerColor = GrisFondo,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 3,
                enabled = !viewModel.estaCargando // Opcional: Bloquea mientras responde
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = { viewModel.enviarMensaje() },
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = VerdeLumi),
                enabled = !viewModel.estaCargando && viewModel.textoNuevo.isNotBlank() // Evita doble envíos
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.chat_enviar), tint = Color.White)
            }
        }
    }

    dialogoFinalizar?.let { salirDespues ->
        AlertDialog(
            onDismissRequest = { dialogoFinalizar = null },
            title = { Text(stringResource(R.string.chat_dialogo_titulo)) },
            text = {
                Text(
                    if (salirDespues) stringResource(R.string.chat_dialogo_salir)
                    else stringResource(R.string.chat_dialogo_guardar)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    dialogoFinalizar = null
                    viewModel.finalizarConversacion()
                    if (salirDespues) onBackClick()
                }) { Text(if (salirDespues) stringResource(R.string.chat_finalizar_salir) else stringResource(R.string.chat_finalizar), color = VerdeLumi) }
            },
            dismissButton = {
                TextButton(onClick = { dialogoFinalizar = null }) { Text(stringResource(R.string.chat_seguir)) }
            }
        )
    }
}

@Composable
fun BurbujaMensaje(mensaje: MensajeChat) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mensaje.esDeLumi) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (mensaje.esDeLumi) 4.dp else 20.dp,
                bottomEnd = if (mensaje.esDeLumi) 20.dp else 4.dp
            ),
            color = if (mensaje.esDeLumi) VerdeSuave else Color.White,
            shadowElevation = if (mensaje.esDeLumi) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(mensaje.texto, fontSize = 15.sp, color = TextoOscuro, lineHeight = 20.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(mensaje.hora, fontSize = 10.sp, color = TextoGris)
            }
        }
    }
}
@Composable
private fun PanelInicioConversacion(
    onIniciar: () -> Unit,
    resumenAnterior: SesionConversacion? = null,
    onVerHistorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.lumi),
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            stringResource(R.string.chat_habla_con_lumi),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(R.string.chat_intro),
            fontSize = 14.sp,
            color = TextoGris,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        FilaInfoInicio(
            icono = Icons.Outlined.ChatBubbleOutline,
            texto = stringResource(R.string.chat_info_finalizar)
        )
        Spacer(modifier = Modifier.height(10.dp))
        FilaInfoInicio(
            icono = Icons.Outlined.Lock,
            texto = stringResource(R.string.chat_info_profesional)
        )

        if (resumenAnterior != null) {
            Spacer(modifier = Modifier.height(10.dp))
            TarjetaResumenConversacion(resumenAnterior)
        }

        Spacer(modifier = Modifier.height(32.dp))
        BotonPrincipal(
            texto = if (resumenAnterior != null) stringResource(R.string.chat_iniciar_nueva) else stringResource(R.string.chat_iniciar),
            onClick = onIniciar
        )
        Spacer(modifier = Modifier.height(4.dp))
        TextButton(onClick = onVerHistorial) {
            Text(stringResource(R.string.chat_ver_historial), color = VerdeLumi)
        }
    }
}

@Composable
private fun FilaInfoInicio(icono: ImageVector, texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(VerdeClaro)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = VerdeLumi, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(texto, fontSize = 13.sp, color = TextoOscuro, lineHeight = 18.sp)
    }
}

@Composable
private fun TarjetaResumenConversacion(sesion: SesionConversacion) {
    val minutos = (((sesion.fechaFin ?: sesion.fechaInicio) - sesion.fechaInicio) / 60_000L).coerceAtLeast(1L)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                stringResource(R.string.chat_finalizada),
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
        }
    }
}
