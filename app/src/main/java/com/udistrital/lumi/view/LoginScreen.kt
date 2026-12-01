package com.udistrital.lumi.view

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udistrital.lumi.model.components.BotonPrincipal
import com.udistrital.lumi.model.components.CampoTexto
import com.udistrital.lumi.model.theme.FondoDegradado
import com.udistrital.lumi.model.theme.RojoSuave
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.TextoOscuro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel, // ViewModel pasado por parámetro para escuchar errores y bloqueo
    onLoginClick: (String, String) -> Unit,
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    val datosValidos = correo.contains("@") && contrasena.length >= 6 && !loginViewModel.estaBloqueado

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoDegradado)
            .padding(horizontal = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            Surface(
                shape = CircleShape,
                color = VerdeLumi,
                modifier = Modifier.size(76.dp),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = stringResource(R.string.login_logo),
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.login_bienvenida),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.login_subtitulo),
                fontSize = 14.sp,
                color = TextoGris,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            CampoTexto(
                etiqueta = stringResource(R.string.campo_correo_mayus),
                valor = correo,
                onValorChange = { correo = it },
                placeholder = stringResource(R.string.login_correo_placeholder),
                icono = Icons.Default.Email,
                tipoTeclado = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            CampoTexto(
                etiqueta = stringResource(R.string.campo_contrasena_mayus),
                valor = contrasena,
                onValorChange = { contrasena = it },
                placeholder = "••••••••",
                icono = Icons.Default.Lock,
                esContrasena = true,
                accionDerecha = {
                    Text(
                        text = stringResource(R.string.login_olvido),
                        fontSize = 12.sp,
                        color = VerdeLumi,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onForgotPasswordClick() }
                    )
                }
            )

            // Mensaje dinámico de error o advertencia de intentos fallidos / bloqueo
            if (loginViewModel.mensajeError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = loginViewModel.mensajeError?.resolver() ?: "",
                    color = RojoSuave,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            BotonPrincipal(
                texto = if (loginViewModel.cargando) stringResource(R.string.login_verificando) else stringResource(R.string.login_iniciar),
                onClick = { onLoginClick(correo, contrasena) },
                habilitado = datosValidos && !loginViewModel.cargando
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = stringResource(R.string.login_o_continua), fontSize = 13.sp, color = TextoGris)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdeLumi),
                border = BorderStroke(1.dp, VerdeLumi)
            ) {
                Text(stringResource(R.string.login_registrarse), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.login_terminos),
                fontSize = 11.sp,
                color = TextoGris,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}