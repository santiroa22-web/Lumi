package com.udistrital.lumi.view

import androidx.compose.ui.res.pluralStringResource
import com.udistrital.lumi.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.lumi.model.components.BarraEstadistica
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.CampoTexto
import com.udistrital.lumi.model.components.ChipRacha
import com.udistrital.lumi.model.components.FondoPastelLumi
import com.udistrital.lumi.model.theme.NaranjaRacha
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.AccesorioMascota
import com.udistrital.lumi.viewmodel.ColorMascotaOpcion
import com.udistrital.lumi.viewmodel.HomeViewModel
import com.udistrital.lumi.viewmodel.MascotaViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MascotaScreen(
    onHablarClick: () -> Unit,
    onCompletarRachaClick: () -> Unit,
    homeViewModel: HomeViewModel,
    viewModel: MascotaViewModel = viewModel()
) {
    var mostrarAlimentar by remember { mutableStateOf(false) }
    var mostrarJugar by remember { mutableStateOf(false) }
    var mostrarPersonalizar by remember { mutableStateOf(false) }

    val colorActual = viewModel.coloresDisponibles[viewModel.colorSeleccionadoIndex]
    val diasRachaActual = homeViewModel.diasRacha
    val rachaCompletadaHoy = homeViewModel.checkInCompletadoHoy

    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Encabezado + Racha sincronizada con el Home
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.nombreMascota,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Text(
                        text = stringResource(R.string.masc_nivel, viewModel.nivel, stringResource(viewModel.estadoAnimoTexto)),
                        fontSize = 13.sp,
                        color = TextoGris
                    )
                }
                ChipRacha(dias = diasRachaActual)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Banner de estado de racha (clickable si falta completarla hoy)
            Surface(
                onClick = {
                    if (!rachaCompletadaHoy) {
                        onCompletarRachaClick()
                    }
                },
                enabled = !rachaCompletadaHoy,
                shape = RoundedCornerShape(16.dp),
                color = if (rachaCompletadaHoy) VerdeClaro else Color.White.copy(alpha = 0.95f),
                border = BorderStroke(
                    1.dp,
                    if (rachaCompletadaHoy) VerdeLumi.copy(alpha = 0.4f) else NaranjaRacha.copy(alpha = 0.45f)
                ),
                shadowElevation = if (rachaCompletadaHoy) 0.dp else 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (rachaCompletadaHoy) Icons.Outlined.CheckCircle else Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (rachaCompletadaHoy) VerdeLumi else NaranjaRacha,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (rachaCompletadaHoy) {
                            stringResource(R.string.masc_racha_registrada, pluralStringResource(R.plurals.dias, diasRachaActual, diasRachaActual))
                        } else {
                            stringResource(R.string.masc_completa_racha)
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoOscuro,
                        modifier = Modifier.weight(1f)
                    )
                    if (!rachaCompletadaHoy) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.masc_ir_racha),
                            tint = NaranjaRacha,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Avatar 3D estilo Lumi
            AvatarMascotaInteractivo(
                colorOpcion = colorActual,
                accesorio = viewModel.accesorioSeleccionado,
                onClick = { viewModel.acariciarMascota() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Burbuja de diálogo / reacción
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = viewModel.mensajeReaccion.resolver(),
                    fontSize = 13.sp,
                    color = TextoOscuro,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botones de acción principales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BotonAccionMascota(
                    titulo = stringResource(R.string.masc_alimentar),
                    icono = Icons.Outlined.Restaurant,
                    fondoIcono = Color(0xFFFFE8D6),
                    tintIcono = Color(0xFFE07A5F),
                    modifier = Modifier.weight(1f),
                    onClick = { mostrarAlimentar = true }
                )
                BotonAccionMascota(
                    titulo = stringResource(R.string.masc_jugar),
                    icono = Icons.Outlined.SportsEsports,
                    fondoIcono = VerdeClaro,
                    tintIcono = VerdeLumi,
                    modifier = Modifier.weight(1f),
                    onClick = { mostrarJugar = true }
                )
                BotonAccionMascota(
                    titulo = stringResource(R.string.masc_estilo),
                    icono = Icons.Outlined.Palette,
                    fondoIcono = Color(0xFFE3E7FF),
                    tintIcono = Color(0xFF6B7AE8),
                    modifier = Modifier.weight(1f),
                    onClick = { mostrarPersonalizar = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Consultar estado de mascota
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.masc_estado_de, viewModel.nombreMascota),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                        Text(
                            text = stringResource(R.string.masc_xp, viewModel.experiencia),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeLumi
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    BarraEstadistica(
                        nombre = stringResource(R.string.masc_energia),
                        valor = viewModel.saciedad,
                        icono = Icons.Outlined.Bolt,
                        colorIcono = Color(0xFFE07A5F)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BarraEstadistica(
                        nombre = stringResource(R.string.masc_felicidad),
                        valor = viewModel.felicidad,
                        icono = Icons.Outlined.SentimentSatisfied,
                        colorIcono = VerdeLumi
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BarraEstadistica(
                        nombre = stringResource(R.string.masc_vinculo),
                        valor = viewModel.vinculo,
                        icono = Icons.Outlined.FavoriteBorder,
                        colorIcono = Color(0xFFE56B6F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            BotonPrincipal(
                texto = stringResource(R.string.masc_hablar_con, viewModel.nombreMascota),
                onClick = {
                    viewModel.registrarInteraccionDiaria()
                    onHablarClick()
                }
            )

            Spacer(modifier = Modifier.height(36.dp))
        }
    }

    // --- DIÁLOGO 1: ALIMENTAR MASCOTA ---
    if (mostrarAlimentar) {
        AlertDialog(
            onDismissRequest = { mostrarAlimentar = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = stringResource(R.string.masc_alimentar_a, viewModel.nombreMascota),
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.masc_elige_comida),
                        fontSize = 13.sp,
                        color = TextoGris
                    )
                    viewModel.menuComidas.forEach { comida ->
                        Surface(
                            onClick = {
                                viewModel.alimentar(comida)
                                mostrarAlimentar = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF6F8FA),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = comida.emoji, fontSize = 26.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(comida.nombre),
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextoOscuro
                                    )
                                    Text(
                                        text = stringResource(R.string.masc_delta_comida, comida.energiaDelta, comida.felicidadDelta),
                                        fontSize = 12.sp,
                                        color = VerdeLumi
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAlimentar = false }) {
                    Text(stringResource(R.string.cerrar), color = TextoGris)
                }
            }
        )
    }

    // --- DIÁLOGO 2: JUGAR CON MASCOTA (MINI-JUEGO) ---
    if (mostrarJugar) {
        DialogoMiniJuegoMascota(
            nombreMascota = viewModel.nombreMascota,
            onDismiss = { mostrarJugar = false },
            onJuegoTerminado = { puntos ->
                viewModel.completarJuego(puntos)
                mostrarJugar = false
            }
        )
    }

    // --- DIÁLOGO 3: PERSONALIZAR MASCOTA ---
    if (mostrarPersonalizar) {
        DialogoPersonalizarMascota(
            viewModel = viewModel,
            onDismiss = { mostrarPersonalizar = false }
        )
    }
}

@Composable
private fun AvatarMascotaInteractivo(
    colorOpcion: ColorMascotaOpcion,
    accesorio: AccesorioMascota,
    onClick: () -> Unit
) {
    val transicion = rememberInfiniteTransition(label = "respiracion_lumi")
    val escala by transicion.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala_lumi"
    )

    val colorLuzSuperior = when (colorOpcion.nombre) {
        "Lavanda" -> Color(0xFFD6F2FF)
        else -> colorOpcion.colorClaro
    }
    val colorMedio = when (colorOpcion.nombre) {
        "Lavanda" -> Color(0xFFC3D5FF)
        else -> colorOpcion.colorClaro.copy(alpha = 0.9f)
    }
    val colorSombraInferior = when (colorOpcion.nombre) {
        "Lavanda" -> Color(0xFFB5B4F8)
        else -> colorOpcion.colorPrincipal
    }

    Box(
        modifier = Modifier
            .size(182.dp)
            .scale(escala)
            .shadow(14.dp, CircleShape, ambientColor = colorSombraInferior, spotColor = colorSombraInferior)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.95f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(134.dp)) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = w / 2f

            // 1. Esfera base con degradado diagonal 3D
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(colorLuzSuperior, colorMedio, colorSombraInferior),
                    start = Offset(w * 0.15f, h * 0.12f),
                    end = Offset(w * 0.88f, h * 0.92f)
                ),
                radius = radius,
                center = center
            )

            // 2. Sombra interna sutil en el borde inferior derecho
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        colorSombraInferior.copy(alpha = 0.45f)
                    ),
                    center = Offset(w * 0.44f, h * 0.42f),
                    radius = radius * 1.05f
                ),
                radius = radius,
                center = center
            )

            // 3. Reflejo blanco suave arriba a la izquierda
            rotate(degrees = -32f, pivot = Offset(w * 0.27f, h * 0.25f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.27f, h * 0.25f),
                        radius = w * 0.24f
                    ),
                    topLeft = Offset(w * 0.13f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.22f)
                )
            }

            // 4. Ojos ovalados más separados y un poco más arriba
            val eyeColor = Color(0xFF3E4E7C)
            val eyeWidth = w * 0.13f
            val eyeHeight = h * 0.17f
            val eyeTop = h * 0.38f

            val leftEyeX = w * 0.21f
            drawOval(
                color = eyeColor,
                topLeft = Offset(leftEyeX, eyeTop),
                size = Size(eyeWidth, eyeHeight)
            )
            drawCircle(
                color = Color(0xFFDCEBFF),
                radius = eyeWidth * 0.26f,
                center = Offset(leftEyeX + eyeWidth * 0.62f, eyeTop + eyeHeight * 0.30f)
            )

            val rightEyeX = w * 0.66f
            drawOval(
                color = eyeColor,
                topLeft = Offset(rightEyeX, eyeTop),
                size = Size(eyeWidth, eyeHeight)
            )
            drawCircle(
                color = Color(0xFFDCEBFF),
                radius = eyeWidth * 0.26f,
                center = Offset(rightEyeX + eyeWidth * 0.62f, eyeTop + eyeHeight * 0.30f)
            )

            // 5. Sonrisa curva centrada y con buen espacio respecto a los ojos
            val smilePath = Path().apply {
                moveTo(w * 0.42f, h * 0.58f)
                quadraticTo(
                    w * 0.50f,
                    h * 0.66f,
                    w * 0.58f,
                    h * 0.58f
                )
            }
            drawPath(
                path = smilePath,
                color = eyeColor,
                style = Stroke(
                    width = w * 0.036f,
                    cap = StrokeCap.Round
                )
            )
        }

        // Accesorio superior o corbatín inferior
        when (accesorio) {
            AccesorioMascota.NINGUNO -> Unit
            AccesorioMascota.ESTRELLA -> {
                Text(
                    text = "⭐",
                    fontSize = 28.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                )
            }
            AccesorioMascota.AUDIFONOS -> {
                Text(
                    text = "🎧",
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                )
            }
            AccesorioMascota.GORRITO -> {
                Text(
                    text = "🧢",
                    fontSize = 30.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                )
            }
            AccesorioMascota.CORBATIN -> {
                Text(
                    text = "🎀",
                    fontSize = 22.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun BotonAccionMascota(
    titulo: String,
    icono: ImageVector,
    fondoIcono: Color,
    tintIcono: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        modifier = modifier.height(86.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icono, contentDescription = titulo, tint = tintIcono)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = titulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoOscuro
            )
        }
    }
}

@Composable
private fun DialogoMiniJuegoMascota(
    nombreMascota: String,
    onDismiss: () -> Unit,
    onJuegoTerminado: (Int) -> Unit
) {
    var puntos by remember { mutableIntStateOf(0) }
    var segundosRestantes by remember { mutableIntStateOf(8) }
    var posX by remember { mutableFloatStateOf(0.5f) }
    var posY by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(Unit) {
        while (segundosRestantes > 0) {
            delay(1000L)
            segundosRestantes -= 1
        }
        onJuegoTerminado(puntos)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.masc_atrapa_luz), fontWeight = FontWeight.Bold, color = TextoOscuro)
                Text("${segundosRestantes}s", fontWeight = FontWeight.Bold, color = VerdeLumi)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.masc_toca_estrellas, nombreMascota, puntos),
                    fontSize = 13.sp,
                    color = TextoGris,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF0F4F8))
                ) {
                    val offsetX = (maxWidth - 48.dp) * posX
                    val offsetY = (maxHeight - 48.dp) * posY

                    Surface(
                        onClick = {
                            puntos += 1
                            posX = Random.nextFloat()
                            posY = Random.nextFloat()
                        },
                        shape = CircleShape,
                        color = VerdeLumi,
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⭐", fontSize = 22.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onJuegoTerminado(puntos) }) {
                Text(stringResource(R.string.terminar), color = VerdeLumi, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DialogoPersonalizarMascota(
    viewModel: MascotaViewModel,
    onDismiss: () -> Unit
) {
    var nombreTemp by remember { mutableStateOf(viewModel.nombreMascota) }
    var colorTempIndex by remember { mutableIntStateOf(viewModel.colorSeleccionadoIndex) }
    var accesorioTemp by remember { mutableStateOf(viewModel.accesorioSeleccionado) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(stringResource(R.string.masc_personalizar), fontWeight = FontWeight.Bold, color = TextoOscuro)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                CampoTexto(
                    etiqueta = stringResource(R.string.masc_nombre_mayus),
                    valor = nombreTemp,
                    onValorChange = { nombreTemp = it },
                    placeholder = "Lumi",
                    icono = Icons.Outlined.Pets
                )

                Text(
                    text = stringResource(R.string.masc_color_aura),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoGris
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    viewModel.coloresDisponibles.forEachIndexed { index, opcion ->
                        val seleccionado = index == colorTempIndex
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(opcion.colorPrincipal)
                                .border(
                                    width = if (seleccionado) 3.dp else 0.dp,
                                    color = if (seleccionado) TextoOscuro else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorTempIndex = index }
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.masc_accesorio),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoGris
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccesorioMascota.entries.forEach { acc ->
                        val seleccionado = acc == accesorioTemp
                        Surface(
                            onClick = { accesorioTemp = acc },
                            shape = RoundedCornerShape(12.dp),
                            color = if (seleccionado) VerdeClaro else Color(0xFFF6F8FA),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(acc.etiqueta),
                                fontSize = 13.sp,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                color = TextoOscuro,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.guardarPersonalizacion(nombreTemp, colorTempIndex, accesorioTemp)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerdeLumi),
                shape = RoundedCornerShape(50)
            ) {
                Text(stringResource(R.string.guardar), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancelar), color = TextoGris)
            }
        }
    )
}