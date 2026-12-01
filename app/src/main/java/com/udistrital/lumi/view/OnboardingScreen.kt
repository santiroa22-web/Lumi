package com.udistrital.lumi.view

import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udistrital.lumi.R
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.theme.FondoSuave
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi

@Composable
fun OnboardingScreen(
    onBackClick: () -> Unit = {},
    onFinishOnboarding: () -> Unit = {}
) {
    BackHandler {
        onBackClick()
    }

    // Colores tomados del tema (ui/theme/Color.kt)
    val colorPrimario = VerdeLumi
    val colorIconoFondo = VerdeClaro
    val colorTextoOscuro = TextoOscuro

    var selectedOcupacion by remember { mutableStateOf<String?>(null) }
    var selectedEntorno by remember { mutableStateOf<String?>(null) }
    var selectedCuidado by remember { mutableStateOf<String?>(null) }

    val todoRespondido = selectedOcupacion != null && selectedEntorno != null && selectedCuidado != null

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSuave)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .padding(bottom = 90.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.onb_bienvenido),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colorTextoOscuro
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.onb_conocerte),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colorTextoOscuro
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mascota Lumi sin fondo + Globo de diálogo
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.lumi),
                    contentDescription = stringResource(R.string.onb_mascota),
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.onb_soy_lumi),
                        fontSize = 13.sp,
                        color = Color(0xFF555555),
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ¿A qué te dedicas actualmente?
            Text(
                text = stringResource(R.string.onb_dedicas),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorTextoOscuro
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionGridCard(
                    title = stringResource(R.string.onb_estudio),
                    icon = Icons.Default.School,
                    isSelected = selectedOcupacion == "Estudio",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedOcupacion = "Estudio" }

                OptionGridCard(
                    title = stringResource(R.string.onb_trabajo),
                    icon = Icons.Default.Work,
                    isSelected = selectedOcupacion == "Trabajo",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedOcupacion = "Trabajo" }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionGridCard(
                    title = stringResource(R.string.onb_estudio_trabajo),
                    icon = Icons.Default.Bolt,
                    isSelected = selectedOcupacion == "Estudio y Trabajo",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedOcupacion = "Estudio y Trabajo" }

                OptionGridCard(
                    title = stringResource(R.string.dom_otro),
                    icon = Icons.Default.AutoAwesome,
                    isSelected = selectedOcupacion == "Otro",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedOcupacion = "Otro" }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ¿Cómo es tu entorno cercano?
            Text(
                text = stringResource(R.string.onb_entorno),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorTextoOscuro
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionGridCard(
                    title = stringResource(R.string.onb_pareja),
                    icon = Icons.Default.FavoriteBorder,
                    isSelected = selectedEntorno == "Tengo pareja",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedEntorno = "Tengo pareja" }

                OptionGridCard(
                    title = stringResource(R.string.onb_familia),
                    icon = Icons.Default.PeopleOutline,
                    isSelected = selectedEntorno == "Vivo con familia",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedEntorno = "Vivo con familia" }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionGridCard(
                    title = stringResource(R.string.onb_solo),
                    icon = Icons.Default.Home,
                    isSelected = selectedEntorno == "Vivo solo/a",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedEntorno = "Vivo solo/a" }

                OptionGridCard(
                    title = stringResource(R.string.onb_mascotas),
                    icon = Icons.Default.Pets,
                    isSelected = selectedEntorno == "Tengo mascotas",
                    modifier = Modifier.weight(1f),
                    colorPrimario = colorPrimario,
                    colorFondoIcono = colorIconoFondo
                ) { selectedEntorno = "Tengo mascotas" }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ¿Qué te gustaría cuidar más?
            Text(
                text = stringResource(R.string.onb_cuidar),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colorTextoOscuro
            )
            Spacer(modifier = Modifier.height(14.dp))

            OptionRowCard(
                title = stringResource(R.string.dom_meta_estres),
                icon = Icons.Default.Air,
                isSelected = selectedCuidado == "Manejo del estrés",
                colorPrimario = colorPrimario,
                colorFondoIcono = colorIconoFondo
            ) { selectedCuidado = "Manejo del estrés" }

            Spacer(modifier = Modifier.height(12.dp))

            OptionRowCard(
                title = stringResource(R.string.dom_meta_relaciones),
                icon = Icons.Default.PeopleOutline,
                isSelected = selectedCuidado == "Relaciones",
                colorPrimario = colorPrimario,
                colorFondoIcono = colorIconoFondo
            ) { selectedCuidado = "Relaciones" }

            Spacer(modifier = Modifier.height(12.dp))

            OptionRowCard(
                title = stringResource(R.string.dom_meta_motivacion),
                icon = Icons.Default.Bolt,
                isSelected = selectedCuidado == "Motivación",
                colorPrimario = colorPrimario,
                colorFondoIcono = colorIconoFondo
            ) { selectedCuidado = "Motivación" }

            Spacer(modifier = Modifier.height(12.dp))

            OptionRowCard(
                title = stringResource(R.string.dom_meta_sueno),
                icon = Icons.Default.NightsStay,
                isSelected = selectedCuidado == "Sueño",
                colorPrimario = colorPrimario,
                colorFondoIcono = colorIconoFondo
            ) { selectedCuidado = "Sueño" }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Botón fijo abajo
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.85f))
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Antes el boton siempre se veia gris aunque ya se hubiera respondido todo.
            // Ahora se activa cuando el usuario responde las 3 preguntas.
            BotonPrincipal(
                texto = stringResource(R.string.onb_comenzar),
                onClick = onFinishOnboarding,
                habilitado = todoRespondido
            )
        }
    }
}

@Composable
fun OptionGridCard(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    colorPrimario: Color,
    colorFondoIcono: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(76.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(2.dp, if (isSelected) colorPrimario else Color.White),
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorPrimario else colorFondoIcono,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else colorPrimario,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun OptionRowCard(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    colorPrimario: Color,
    colorFondoIcono: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(2.dp, if (isSelected) colorPrimario else Color.White),
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorPrimario else colorFondoIcono,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else colorPrimario,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2B2B)
            )
        }
    }
}