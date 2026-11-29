package com.udistrital.lumi.view

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.lumi.model.components.ChipRacha
import com.udistrital.lumi.model.components.FondoPastelLumi
import com.udistrital.lumi.model.components.iconoAnimo
import com.udistrital.lumi.model.theme.NaranjaRacha
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.CalendarioViewmodel
import com.udistrital.lumi.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarioScreen(
    homeViewModel: HomeViewModel,
    viewModel: CalendarioViewmodel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Sincronizar con el reloj real del teléfono al entrar o volver de Ajustes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                homeViewModel.sincronizarConRelojDispositivo(context)
                viewModel.sincronizarFechaActual(homeViewModel.fechaHoyIso)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val analisis = remember(
        homeViewModel.historialAnimos.toMap(),
        homeViewModel.historialDetallado.toMap(),
        homeViewModel.diasRacha,
        homeViewModel.nombreUsuario
    ) {
        viewModel.analizarRegistros(
            historial = homeViewModel.historialAnimos,
            historialDetallado = homeViewModel.historialDetallado,
            diasRacha = homeViewModel.diasRacha,
            nombreUsuario = homeViewModel.nombreUsuario
        )
    }

    FondoPastelLumi {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Encabezado con fecha real del celular y racha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calendario y Reportes",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Text(
                        text = "Hoy: ${formatearFechaBonita(homeViewModel.fechaHoyIso)}",
                        fontSize = 13.sp,
                        color = TextoGris
                    )
                }
                ChipRacha(dias = homeViewModel.diasRacha)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TARJETA DEL CALENDARIO MENSUAL REAL
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.mesAnterior() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Mes anterior",
                                tint = TextoOscuro
                            )
                        }
                        Text(
                            text = viewModel.obtenerTituloMes(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                        IconButton(onClick = { viewModel.mesSiguiente() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Mes siguiente",
                                tint = TextoOscuro
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cabecera días de la semana
                    val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        diasSemana.forEach { d ->
                            Text(
                                text = d,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoGris,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cuadrícula real del mes
                    CuadriculaMesReal(
                        anio = viewModel.anioSeleccionado,
                        mes = viewModel.mesSeleccionado,
                        hoyIso = homeViewModel.fechaHoyIso,
                        fechaSeleccionadaIso = viewModel.fechaSeleccionadaIso,
                        historial = homeViewModel.historialAnimos,
                        onDiaClick = { viewModel.seleccionarFecha(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFEDF2F7))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Detalle del día seleccionado (ánimo + preguntas de vínculos/estrés/pausa)
                    val animoDiaSeleccionado = homeViewModel.historialAnimos[viewModel.fechaSeleccionadaIso]
                    val detalleDia = homeViewModel.historialDetallado[viewModel.fechaSeleccionadaIso]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatearFechaBonita(viewModel.fechaSeleccionadaIso),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoOscuro
                            )
                            Text(
                                text = "Estado: ${viewModel.etiquetaAnimo(animoDiaSeleccionado)}",
                                fontSize = 12.sp,
                                color = if (animoDiaSeleccionado != null) VerdeLumi else TextoGris
                            )
                            if (detalleDia != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Familia: ${detalleDia.relacionFamilia} • Compañía: ${detalleDia.compania}",
                                    fontSize = 11.sp,
                                    color = TextoGris
                                )
                                Text(
                                    text = "Estrés: ${detalleDia.nivelEstres} • Pausa activa: ${if (detalleDia.pausaCompletada) "Completada" else "Omitida"}",
                                    fontSize = 11.sp,
                                    color = TextoGris
                                )
                            }
                        }
                        if (animoDiaSeleccionado != null) {
                            Icon(
                                imageVector = iconoAnimo(animoDiaSeleccionado),
                                contentDescription = null,
                                tint = colorPorAnimo(animoDiaSeleccionado),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ----------------------------------------------------------
            // REPORTE DE ANÁLISIS EMOCIONAL (5 PUNTOS DEL MÓDULO)
            // ----------------------------------------------------------
            Text(
                text = "Reporte de Bienestar y Patrones",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Spacer(modifier = Modifier.height(10.dp))

            // 1. ANALIZAR REGISTROS DEL USUARIO (ÁNIMO + ENTORNO/VÍNCULOS)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Análisis de registros, entorno y vínculos",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CajaMetricaReporte(
                            titulo = "Registros",
                            valor = "${analisis.totalRegistros}",
                            modifier = Modifier.weight(1f)
                        )
                        CajaMetricaReporte(
                            titulo = "Bienestar",
                            valor = "${((analisis.promedioNumerico / 4f) * 100f).toInt()}%",
                            modifier = Modifier.weight(1f)
                        )
                        CajaMetricaReporte(
                            titulo = "Predomina",
                            valor = analisis.estadoPredominante,
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Distribución por estado emocional
                    val maxConteo = (analisis.conteoPorEstado.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    analisis.conteoPorEstado.forEach { (etiqueta, cantidad) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = etiqueta,
                                fontSize = 12.sp,
                                color = TextoOscuro,
                                modifier = Modifier.width(68.dp)
                            )
                            LinearProgressIndicator(
                                progress = { cantidad.toFloat() / maxConteo },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = VerdeLumi,
                                trackColor = Color(0xFFEDF2F7)
                            )
                            Text(
                                text = "$cantidad",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoGris,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF6F9F8),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = analisis.resumenEntornoVinculos,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = TextoGris,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. IDENTIFICAR CAMBIOS EN LOS REGISTROS
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    val colorTendencia = when (analisis.tendenciaPositiva) {
                        true -> VerdeLumi
                        false -> NaranjaRacha
                        null -> Color(0xFF6B7AE8)
                    }
                    val iconoTendencia = when (analisis.tendenciaPositiva) {
                        true -> Icons.Outlined.TrendingUp
                        false -> Icons.Outlined.TrendingDown
                        null -> Icons.Outlined.TrendingFlat
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorTendencia.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(iconoTendencia, contentDescription = null, tint = colorTendencia)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "2. Cambios detectados: ${analisis.tituloCambio}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = analisis.detalleCambio,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextoGris
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. IDENTIFICAR POSIBLES PATRONES
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Psychology,
                            contentDescription = null,
                            tint = Color(0xFF6B7AE8),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "3. Posibles patrones identificados",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    analisis.patronesDetectados.forEach { patron ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF5F7FF),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = patron,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = TextoOscuro,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. RESUMEN DE EVOLUCIÓN
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "4. Resumen de evolución",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = analisis.resumenEvolucion,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextoGris
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. RECOMENDACIONES DE APOYO
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VerdeClaro.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, VerdeLumi.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "5. Recomendaciones de apoyo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    analisis.recomendaciones.forEach { rec ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = VerdeLumi,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = rec,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = TextoOscuro,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // BOTONES DE DESCARGA PDF Y ENVÍO POR CORREO
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.generarYGuardarPdf(
                            context = context,
                            nombreUsuario = homeViewModel.nombreUsuario,
                            diasRacha = homeViewModel.diasRacha,
                            analisis = analisis
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeLumi),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(
                        Icons.Outlined.PictureAsPdf,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Descargar PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        viewModel.enviarReportePorCorreo(
                            context = context,
                            nombreUsuario = homeViewModel.nombreUsuario,
                            diasRacha = homeViewModel.diasRacha,
                            analisis = analisis
                        )
                    },
                    border = BorderStroke(1.5.dp, VerdeLumi),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(
                        Icons.Outlined.Email,
                        contentDescription = null,
                        tint = VerdeLumi,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar correo", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VerdeLumi)
                }
            }

            // Confirmación de descarga + botón para abrir el PDF
            viewModel.mensajeArchivo?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            color = TextoOscuro,
                            modifier = Modifier.weight(1f)
                        )
                        viewModel.ultimoPdfUri?.let { uri ->
                            TextButton(onClick = {
                                val verIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                try {
                                    context.startActivity(verIntent)
                                } catch (_: Exception) {
                                }
                            }) {
                                Text("Abrir", color = VerdeLumi, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun CuadriculaMesReal(
    anio: Int,
    mes: Int,
    hoyIso: String,
    fechaSeleccionadaIso: String,
    historial: Map<String, Int>,
    onDiaClick: (String) -> Unit
) {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, anio)
        set(Calendar.MONTH, mes)
        set(Calendar.DAY_OF_MONTH, 1)
    }

    val diasEnMes = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val primerDiaSemana = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    val celdas = mutableListOf<Int?>()
    repeat(primerDiaSemana) { celdas.add(null) }
    for (dia in 1..diasEnMes) { celdas.add(dia) }
    while (celdas.size % 7 != 0) { celdas.add(null) }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        celdas.chunked(7).forEach { semana ->
            Row(modifier = Modifier.fillMaxWidth()) {
                semana.forEach { dia ->
                    if (dia == null) {
                        Box(modifier = Modifier.weight(1f).height(40.dp))
                    } else {
                        cal.set(Calendar.DAY_OF_MONTH, dia)
                        val fechaIso = sdf.format(cal.time)
                        val animo = historial[fechaIso]
                        val esHoy = fechaIso == hoyIso
                        val esSeleccionado = fechaIso == fechaSeleccionadaIso

                        val fondoDia = when {
                            animo != null -> colorPorAnimo(animo).copy(alpha = 0.22f)
                            esHoy -> VerdeClaro
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(fondoDia)
                                .border(
                                    width = if (esSeleccionado || esHoy) 1.5.dp else 0.dp,
                                    color = if (esSeleccionado) VerdeLumi else if (esHoy) NaranjaRacha else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onDiaClick(fechaIso) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$dia",
                                fontSize = 13.sp,
                                fontWeight = if (esHoy || animo != null) FontWeight.Bold else FontWeight.Normal,
                                color = TextoOscuro
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CajaMetricaReporte(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF6F9F8),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeLumi,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = titulo,
                fontSize = 11.sp,
                color = TextoGris
            )
        }
    }
}

private fun colorPorAnimo(animo: Int): Color = when (animo) {
    0 -> Color(0xFFEB6E60) // Triste / Mal
    1 -> Color(0xFFF4A261) // Estresado / Bajo
    2 -> Color(0xFF8D99AE) // Neutral
    3 -> VerdeLumi         // Tranquilo / Bien
    4 -> Color(0xFF2EC4B6) // Excelente / Genial
    else -> Color.Transparent
}

private fun formatearFechaBonita(fechaIso: String): String {
    val cal = HomeViewModel.parsearFechaIso(fechaIso)
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return "${cal.get(Calendar.DAY_OF_MONTH)} ${meses[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
}