package com.udistrital.lumi.view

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
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.GrisFondo
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.model.theme.VerdeSuave
import com.udistrital.lumi.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    onBackClick: () -> Unit = {},
    onSolicitarAcompanamiento: () -> Unit = {},
    viewModel: ChatViewModel = viewModel()
) {
    val estadoLista = rememberLazyListState()

    // Cada vez que se agrega un mensaje O cambia el estado de carga, hace scroll al final
    LaunchedEffect(viewModel.mensajes.size, viewModel.estaCargando) {
        if (viewModel.mensajes.isNotEmpty() || viewModel.estaCargando) {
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
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
                    Text("Lumi", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextoOscuro)
                    Text(
                        if (viewModel.conversacionActiva) "en conversación" else "espacio seguro",
                        fontSize = 12.sp,
                        color = VerdeLumi
                    )
                }
                IconButton(onClick = { }) { Icon(Icons.Outlined.Info, contentDescription = "Información") }
                Box {
                    var menuAbierto by remember { mutableStateOf(false) }
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        DropdownMenuItem(
                            text = { Text("Solicitar acompañamiento psicológico") },
                            leadingIcon = { Icon(Icons.Outlined.Psychology, contentDescription = null) },
                            onClick = {
                                menuAbierto = false
                                onSolicitarAcompanamiento()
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
                    Text("HOY", fontSize = 11.sp, color = TextoGris)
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
                                text = "Lumi está pensando...",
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
                placeholder = { Text("Escribe un mensaje a Lumi", color = Color.LightGray) },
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
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.White)
            }
        }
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
            "Habla con Lumi",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Un espacio para contar cómo te sientes. Lumi te escucha y te acompaña con apoyo emocional.",
            fontSize = 14.sp,
            color = TextoGris,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        FilaInfoInicio(
            icono = Icons.Outlined.ChatBubbleOutline,
            texto = "Puedes finalizar la conversación cuando quieras."
        )
        Spacer(modifier = Modifier.height(10.dp))
        FilaInfoInicio(
            icono = Icons.Outlined.Lock,
            texto = "Lumi no reemplaza a un profesional. Si lo necesitas, puedes pedir acompañamiento psicológico."
        )

        Spacer(modifier = Modifier.height(32.dp))
        BotonPrincipal(texto = "Iniciar conversación", onClick = onIniciar)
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
