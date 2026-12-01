package com.udistrital.lumi.view

import com.udistrital.lumi.model.TextosDominio
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.lumi.R
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.EncabezadoCheckIn
import com.udistrital.lumi.model.theme.AmarilloEnergia
import com.udistrital.lumi.model.theme.FondoSuave
import com.udistrital.lumi.model.theme.GrisBoton
import com.udistrital.lumi.model.theme.NaranjaRacha
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.model.theme.VerdeSuave
import com.udistrital.lumi.viewmodel.Carta
import com.udistrital.lumi.viewmodel.CheckInViewModel

// PASO 1
@Composable
fun CheckInAnimoScreen(
    onCerrar: () -> Unit = {},
    onContinuar: () -> Unit = {},
    diasRacha: Int = 0,
    viewModel: CheckInViewModel = viewModel()
) {
    val opciones = listOf(
        "Excelente" to Icons.Default.FavoriteBorder,
        "Tranquilo" to Icons.Default.SentimentSatisfied,
        "Neutral" to Icons.Default.SentimentNeutral,
        "Estresado" to Icons.Default.SentimentDissatisfied,
        "Triste" to Icons.Default.SentimentVeryDissatisfied
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSuave)
            .padding(20.dp)
    ) {
        EncabezadoCheckIn(paso = 1, diasRacha = diasRacha, onCerrar = onCerrar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(VerdeClaro, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(painter = painterResource(id = R.drawable.lumi), contentDescription = null, modifier = Modifier.size(120.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(stringResource(R.string.home_como_te_sientes), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(
                stringResource(R.string.checkin_subtitulo),
                fontSize = 14.sp,
                color = TextoGris,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            opciones.forEach { (texto, icono) ->
                OpcionLista(
                    texto = TextosDominio.texto(texto),
                    icono = icono,
                    seleccionada = viewModel.animoSeleccionado == texto
                ) {
                    viewModel.seleccionarAnimo(texto)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BotonPrincipal(texto = stringResource(R.string.continuar), onClick = onContinuar, habilitado = viewModel.animoSeleccionado != null)
    }
}

@Composable
fun OpcionLista(texto: String, icono: ImageVector, seleccionada: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (seleccionada) VerdeClaro else Color.White,
        border = BorderStroke(2.dp, if (seleccionada) VerdeLumi else Color.White),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = if (seleccionada) VerdeLumi else TextoGris)
            Spacer(modifier = Modifier.width(14.dp))
            Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextoOscuro)
        }
    }
}

// PASO 2 - Pausa activa
@Composable
fun PausaActivaScreen(
    onCerrar: () -> Unit = {},
    onContinuar: () -> Unit = {},
    diasRacha: Int = 0,
    viewModel: CheckInViewModel = viewModel()
) {
    val baraja = viewModel.obtenerCartas()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoCalido())
            .padding(20.dp)
    ) {
        EncabezadoCheckIn(paso = 2, titulo = stringResource(R.string.checkin_pausa_activa), diasRacha = diasRacha, onCerrar = onCerrar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(stringResource(R.string.checkin_entrena), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(
                stringResource(R.string.checkin_entrena_sub),
                fontSize = 14.sp,
                color = TextoGris,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            for (fila in 0 until 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 2) {
                        val carta = baraja[fila * 2 + col]
                        val visible = carta.id in viewModel.encontradas || carta.id in viewModel.volteadas
                        CartaMemoria(
                            carta = carta,
                            visible = visible,
                            encontrada = carta.id in viewModel.encontradas,
                            modifier = Modifier.weight(1f)
                        ) {
                            viewModel.voltearCarta(carta.id)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (viewModel.juegoTerminado) {
                Text(stringResource(R.string.checkin_pausa_completa), color = VerdeLumi, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BotonPrincipal(texto = if (viewModel.juegoTerminado) stringResource(R.string.continuar) else stringResource(R.string.saltar), onClick = onContinuar)
    }
}

private fun fondoCalido() = Brush.verticalGradient(
    listOf(Color(0xFFF3E6DD), Color(0xFFF7F1EC), Color(0xFFF4F6F9))
)

@Composable
fun CartaMemoria(
    carta: Carta,
    visible: Boolean,
    encontrada: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorFondo by animateColorAsState(
        targetValue = when {
            encontrada -> VerdeSuave
            visible -> VerdeLumi
            else -> Color(0xFF26A69A)
        },
        label = "colorCarta"
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colorFondo,
        shadowElevation = 2.dp,
        modifier = modifier
            .aspectRatio(1.1f)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (visible) carta.icono else Icons.Default.Psychology,
                contentDescription = null,
                tint = if (visible) Color.White else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(44.dp)
            )
        }
    }
}

// PASO 3 - Entorno y vínculos
@Composable
fun VinculosScreen(
    onCerrar: () -> Unit = {},
    onFinalizar: () -> Unit = {},
    diasRacha: Int = 0,
    viewModel: CheckInViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSuave)
            .padding(20.dp)
    ) {
        EncabezadoCheckIn(paso = 3, diasRacha = diasRacha, onCerrar = onCerrar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(stringResource(R.string.checkin_vinculos_titulo), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(stringResource(R.string.checkin_vinculos_sub), fontSize = 14.sp, color = TextoGris)
            Spacer(modifier = Modifier.height(16.dp))

            viewModel.preguntas.forEach { (pregunta, opciones) ->
                Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(TextosDominio.texto(pregunta), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextoOscuro)
                        Spacer(modifier = Modifier.height(10.dp))
                        FilasDeChips(
                            opciones = opciones,
                            seleccionada = viewModel.respuestas[pregunta],
                            onSeleccion = { respuesta ->
                                viewModel.seleccionarRespuesta(pregunta, respuesta)
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BotonPrincipal(
            texto = stringResource(R.string.checkin_finalizar),
            onClick = onFinalizar,
            habilitado = viewModel.respuestas.size == viewModel.preguntas.size
        )
    }
}

@Composable
fun FilasDeChips(opciones: List<String>, seleccionada: String?, onSeleccion: (String) -> Unit) {
    opciones.chunked(2).forEach { par ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            par.forEach { opcion ->
                val activa = opcion == seleccionada
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (activa) VerdeLumi else Color.White,
                    border = BorderStroke(1.dp, if (activa) VerdeLumi else GrisBoton),
                    modifier = Modifier.clickable { onSeleccion(opcion) }
                ) {
                    Text(
                        TextosDominio.texto(opcion),
                        fontSize = 13.sp,
                        color = if (activa) Color.White else TextoOscuro,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// Pantalla final: racha aumentada
@Composable
fun RachaScreen(
    diasRacha: Int,
    onVolver: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSuave)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Surface(shape = CircleShape, color = VerdeClaro, modifier = Modifier.size(52.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = VerdeLumi, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.racha_aumentada), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Spacer(modifier = Modifier.height(16.dp))

        Surface(shape = RoundedCornerShape(50), color = Color.White, shadowElevation = 2.dp) {
            Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = NaranjaRacha, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("$diasRacha", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Spacer(modifier = Modifier.width(6.dp))
                Text(pluralStringResource(R.plurals.dias_palabra, diasRacha), fontSize = 14.sp, color = TextoGris)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(200.dp)
                .background(Color(0xFFE8EAF6), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(id = R.drawable.lumi), contentDescription = null, modifier = Modifier.size(150.dp))
            Icon(
                Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = AmarilloEnergia,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text(stringResource(R.string.recompensas), fontSize = 12.sp, letterSpacing = 2.sp, color = TextoGris)
        Spacer(modifier = Modifier.height(12.dp))
        TarjetaRecompensa(stringResource(R.string.recompensa_dia), stringResource(R.string.recompensa_dia_sub))
        Spacer(modifier = Modifier.height(10.dp))
        TarjetaRecompensa(stringResource(R.string.recompensa_pts), stringResource(R.string.recompensa_pts_sub))

        Spacer(modifier = Modifier.height(28.dp))
        BotonPrincipal(texto = stringResource(R.string.volver_inicio), onClick = onVolver)
    }
}

@Composable
fun TarjetaRecompensa(titulo: String, subtitulo: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VerdeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(subtitulo, fontSize = 13.sp, color = TextoGris)
        }
    }
}