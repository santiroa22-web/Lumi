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
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    onBack: () -> Unit
) {
    FondoPastelLumi {
        val enviada = viewModel.solicitudEnviada
        if (enviada != null) {
            ConfirmacionSolicitud(
                fecha = formatearFechaHora(enviada.fechaCreacion),
                modalidad = enviada.modalidad,
                franja = enviada.franjaHoraria,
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
