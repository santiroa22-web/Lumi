package com.udistrital.lumi.view

import com.udistrital.lumi.model.TextosDominio
import com.udistrital.lumi.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.CampoTexto
import com.udistrital.lumi.model.components.EncabezadoVolver
import com.udistrital.lumi.model.components.FondoPastelLumi
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.PerfilViewmodel

private val RojoEliminar = Color(0xFFEB6E60)

// ---------------------------------------------------------
// 1. MI PERFIL
// ---------------------------------------------------------
@Composable
fun PerfilScreen(
    viewModel: PerfilViewmodel,
    onBack: () -> Unit,
    onIrACambiarCorreo: () -> Unit,
    onIrAMisMetas: () -> Unit,
    onIrAEliminarCuenta: () -> Unit,
    onIrASolicitarAcompanamiento: () -> Unit = {},
    onIrAAutorizarHistorial: () -> Unit = {},
    onIrAHistorialAcompanamiento: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EncabezadoVolver(onVolver = onBack)

            Text(
                text = stringResource(R.string.perfil_titulo),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFD6DCFF), Color(0xFF9EA9F0))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "• ◡ •",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D325A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = viewModel.nombreUsuario,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                text = viewModel.rolUsuario.resolver(),
                fontSize = 13.sp,
                color = TextoGris,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_cambiar_correo),
                icono = Icons.Outlined.MarkEmailRead,
                fondoIcono = VerdeClaro,
                tintIcono = VerdeLumi,
                onClick = onIrACambiarCorreo
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_metas),
                icono = Icons.Outlined.StarBorder,
                fondoIcono = VerdeClaro,
                tintIcono = VerdeLumi,
                onClick = onIrAMisMetas
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_acompanamiento),
                icono = Icons.Outlined.Psychology,
                fondoIcono = VerdeClaro,
                tintIcono = VerdeLumi,
                onClick = onIrASolicitarAcompanamiento
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_historial),
                icono = Icons.Outlined.History,
                fondoIcono = VerdeClaro,
                tintIcono = VerdeLumi,
                onClick = onIrAHistorialAcompanamiento
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_privacidad),
                icono = Icons.Outlined.Lock,
                fondoIcono = VerdeClaro,
                tintIcono = VerdeLumi,
                onClick = onIrAAutorizarHistorial
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_eliminar),
                icono = Icons.Outlined.WarningAmber,
                fondoIcono = Color(0xFFFDE4E1),
                tintIcono = RojoEliminar,
                onClick = onIrAEliminarCuenta
            )

            Spacer(modifier = Modifier.height(14.dp))

            TarjetaOpcionPerfil(
                titulo = stringResource(R.string.perfil_cerrar_sesion),
                icono = Icons.AutoMirrored.Outlined.Logout,
                fondoIcono = Color(0xFFE3E7FF),
                tintIcono = Color(0xFF6B7AE8),
                onClick = { viewModel.cerrarSesion(onSesionCerrada = onCerrarSesion) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TarjetaOpcionPerfil(
    titulo: String,
    icono: ImageVector,
    fondoIcono: Color,
    tintIcono: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icono, contentDescription = null, tint = tintIcono)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoOscuro
            )
        }
    }
}

// ---------------------------------------------------------
// 2. CAMBIAR CORREO
// ---------------------------------------------------------
@Composable
fun CambiarCorreoScreen(
    viewModel: PerfilViewmodel,
    onBack: () -> Unit
) {
    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            EncabezadoVolver(onVolver = {
                viewModel.limpiarEstadoCorreo()
                onBack()
            })

            Text(
                text = stringResource(R.string.perfil_cambiar_correo),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )

            if (viewModel.correoActual.isNotBlank()) {
                Text(
                    text = stringResource(R.string.perfil_correo_actual, viewModel.correoActual),
                    fontSize = 13.sp,
                    color = TextoGris,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE3E7FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Drafts,
                    contentDescription = null,
                    tint = Color(0xFF6B7AE8),
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            CampoTexto(
                etiqueta = stringResource(R.string.perfil_nuevo_correo_mayus),
                valor = viewModel.nuevoCorreoInput,
                onValorChange = {
                    viewModel.nuevoCorreoInput = it
                    viewModel.errorCorreo = null
                    viewModel.mensajeExitoCorreo = null
                },
                placeholder = stringResource(R.string.perfil_nuevo_correo_placeholder),
                icono = Icons.Outlined.Email,
                tipoTeclado = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(18.dp))

            CampoTexto(
                etiqueta = stringResource(R.string.perfil_contrasena_actual_mayus),
                valor = viewModel.contrasenaCorreoInput,
                onValorChange = {
                    viewModel.contrasenaCorreoInput = it
                    viewModel.errorCorreo = null
                    viewModel.mensajeExitoCorreo = null
                },
                placeholder = "••••••••",
                icono = Icons.Outlined.Lock,
                esContrasena = true,
                mostrarOjoContrasena = true
            )

            viewModel.errorCorreo?.let { mensajeError ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensajeError.resolver(),
                    color = RojoEliminar,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            viewModel.mensajeExitoCorreo?.let { mensajeExito ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VerdeClaro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mensajeExito.resolver(),
                        color = TextoOscuro,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            val botonHabilitado = viewModel.nuevoCorreoInput.isNotBlank() &&
                    viewModel.contrasenaCorreoInput.isNotBlank() &&
                    !viewModel.cargandoCorreo

            BotonPrincipal(
                texto = if (viewModel.cargandoCorreo) stringResource(R.string.perfil_actualizando) else stringResource(R.string.perfil_actualizar_correo),
                onClick = { viewModel.actualizarCorreo() },
                habilitado = botonHabilitado
            )

            TextButton(
                onClick = {
                    viewModel.limpiarEstadoCorreo()
                    onBack()
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.volver),
                    color = TextoOscuro,
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ---------------------------------------------------------
// 3. MIS METAS
// ---------------------------------------------------------
@Composable
fun MisMetasScreen(
    viewModel: PerfilViewmodel,
    onBack: () -> Unit
) {
    val metasDisponibles = listOf(
        Triple("Manejo del estrés", Icons.Outlined.Spa, Pair(Color(0xFFFFE8D6), Color(0xFFE07A5F))),
        Triple("Relaciones", Icons.Outlined.FavoriteBorder, Pair(Color(0xFFFFE0E6), Color(0xFFE56B6F))),
        Triple("Motivación", Icons.Outlined.Bolt, Pair(Color(0xFFDFF6F0), VerdeLumi)),
        Triple("Sueño", Icons.Outlined.NightlightRound, Pair(Color(0xFFE3E7FF), Color(0xFF6B7AE8)))
    )

    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            EncabezadoVolver(onVolver = onBack)

            Text(
                text = stringResource(R.string.perfil_mis_metas),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Text(
                text = stringResource(R.string.onb_cuidar),
                fontSize = 15.sp,
                color = TextoGris,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            metasDisponibles.forEach { (titulo, icono, colores) ->
                val seleccionada = viewModel.metasSeleccionadas.contains(titulo)

                Surface(
                    onClick = { viewModel.toggleMeta(titulo) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    border = if (seleccionada) BorderStroke(1.5.dp, VerdeLumi) else null,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colores.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icono,
                                contentDescription = null,
                                tint = colores.second
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = TextosDominio.texto(titulo),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoOscuro,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = seleccionada,
                            onCheckedChange = { viewModel.toggleMeta(titulo) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = VerdeLumi,
                                uncheckedColor = Color(0xFFCBD2D9)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.perfil_meta_diaria),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoOscuro
            )
            Text(
                text = stringResource(R.string.perfil_meta_diaria_sub),
                fontSize = 12.sp,
                color = TextoGris,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
            OutlinedTextField(
                value = viewModel.metaDiaria,
                onValueChange = viewModel::onMetaDiariaChange,
                placeholder = { Text(stringResource(R.string.perfil_meta_diaria_placeholder), fontSize = 13.sp) },
                supportingText = {
                    Text(
                        stringResource(R.string.perfil_meta_diaria_contador, viewModel.metaDiaria.length),
                        fontSize = 11.sp,
                        color = TextoGris
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 90.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = VerdeLumi,
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            BotonPrincipal(
                texto = stringResource(R.string.perfil_guardar_metas),
                onClick = {
                    viewModel.guardarPerfilEnFirestore()
                    onBack()
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ---------------------------------------------------------
// 4. ELIMINAR CUENTA
// ---------------------------------------------------------
@Composable
fun EliminarCuentaScreen(
    viewModel: PerfilViewmodel,
    onBack: () -> Unit,
    onCuentaEliminadaALogin: () -> Unit
) {
    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            EncabezadoVolver(onVolver = {
                viewModel.errorEliminar = null
                onBack()
            })

            Text(
                text = stringResource(R.string.perfil_eliminar),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.perfil_lamentamos),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(R.string.perfil_eliminar_aviso))
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoOscuro)) {
                                append(stringResource(R.string.perfil_eliminar_irreversible))
                            }
                        },
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextoGris,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            CampoTexto(
                etiqueta = stringResource(R.string.perfil_contrasena_actual_mayus),
                valor = viewModel.contrasenaEliminarInput,
                onValorChange = {
                    viewModel.contrasenaEliminarInput = it
                    viewModel.errorEliminar = null
                },
                placeholder = "••••••••",
                icono = Icons.Outlined.Lock,
                esContrasena = true,
                mostrarOjoContrasena = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.entiendeConsecuencias = !viewModel.entiendeConsecuencias
                    }
            ) {
                Checkbox(
                    checked = viewModel.entiendeConsecuencias,
                    onCheckedChange = { viewModel.entiendeConsecuencias = it },
                    colors = CheckboxDefaults.colors(checkedColor = VerdeLumi)
                )
                Text(
                    text = stringResource(R.string.perfil_entiendo),
                    fontSize = 14.sp,
                    color = TextoOscuro
                )
            }

            viewModel.errorEliminar?.let { mensajeError ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mensajeError.resolver(),
                    color = RojoEliminar,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val botonHabilitado = viewModel.entiendeConsecuencias &&
                    viewModel.contrasenaEliminarInput.isNotBlank() &&
                    !viewModel.cargandoEliminar

            BotonPrincipal(
                texto = if (viewModel.cargandoEliminar) stringResource(R.string.perfil_eliminando) else stringResource(R.string.perfil_eliminar_permanente),
                onClick = {
                    viewModel.eliminarCuenta(onCuentaEliminada = onCuentaEliminadaALogin)
                },
                habilitado = botonHabilitado,
                mostrarFlecha = false,
                colorContenedor = RojoEliminar
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}