package com.udistrital.lumi.model.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.udistrital.lumi.model.theme.TextoGris
import com.udistrital.lumi.model.theme.VerdeClaro
import com.udistrital.lumi.model.theme.VerdeLumi
import com.udistrital.lumi.view.AutorizarHistorialScreen
import com.udistrital.lumi.view.CalendarioScreen
import com.udistrital.lumi.view.CambiarCorreoScreen
import com.udistrital.lumi.view.ChatScreen
import com.udistrital.lumi.view.CheckInAnimoScreen
import com.udistrital.lumi.view.DetalleConversacionScreen
import com.udistrital.lumi.view.DiarioScreen
import com.udistrital.lumi.view.HistorialAcompanamientoScreen
import com.udistrital.lumi.view.EliminarCuentaScreen
import com.udistrital.lumi.view.HomeScreen
import com.udistrital.lumi.view.LoginScreen
import com.udistrital.lumi.view.MascotaScreen
import com.udistrital.lumi.view.MisMetasScreen
import com.udistrital.lumi.view.OlvidoContrasenaScreen
import com.udistrital.lumi.view.OnboardingScreen
import com.udistrital.lumi.view.PausaActivaScreen
import com.udistrital.lumi.view.PerfilScreen
import com.udistrital.lumi.view.RachaScreen
import com.udistrital.lumi.view.RegisterScreen
import com.udistrital.lumi.view.RespiracionScreen
import com.udistrital.lumi.view.SolicitarAcompanamientoScreen
import com.udistrital.lumi.view.VinculosScreen
import com.udistrital.lumi.viewmodel.AcompanamientoViewModel
import com.udistrital.lumi.viewmodel.CheckInViewModel
import com.udistrital.lumi.viewmodel.DiarioViewModel
import com.udistrital.lumi.viewmodel.HomeViewModel
import com.udistrital.lumi.viewmodel.LoginViewModel
import com.udistrital.lumi.viewmodel.MascotaViewModel
import com.udistrital.lumi.viewmodel.PerfilViewmodel
import com.udistrital.lumi.viewmodel.RecuperacionViewModel
import com.udistrital.lumi.viewmodel.RegisterViewModel

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val OLVIDO_CONTRASENA = "olvido_contrasena"
    const val ONBOARDING = "onboarding"
    const val INICIO = "inicio"
    const val CALENDARIO = "calendario"
    const val MASCOTA = "mascota"
    const val CHAT = "chat"
    const val CHECKIN_ANIMO = "checkin_animo"
    const val CHECKIN_PAUSA = "checkin_pausa"
    const val CHECKIN_VINCULOS = "checkin_vinculos"
    const val RACHA = "racha"
    const val RESPIRACION = "respiracion"
    const val DIARIO = "diario"
    const val PERFIL = "perfil"
    const val CAMBIAR_CORREO = "cambiar_correo"
    const val MIS_METAS = "mis_metas"
    const val ELIMINAR_CUENTA = "eliminar_cuenta"
    const val SOLICITAR_ACOMPANAMIENTO = "solicitar_acompanamiento"
    const val AUTORIZAR_HISTORIAL = "autorizar_historial"
    const val HISTORIAL_ACOMPANAMIENTO = "historial_acompanamiento"
    const val DETALLE_CONVERSACION = "detalle_conversacion/{sesionId}"

    fun detalleConversacion(sesionId: String) = "detalle_conversacion/$sesionId"
}

data class ItemBarra(val ruta: String, val titulo: String, val icono: ImageVector)

val itemsBarra = listOf(
    ItemBarra(Rutas.INICIO, "Inicio", Icons.Default.Home),
    ItemBarra(Rutas.CALENDARIO, "Calendario", Icons.Default.CalendarMonth),
    ItemBarra(Rutas.MASCOTA, "Mascota", Icons.Default.FavoriteBorder)
)

@Composable
fun LumiApp() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val loginViewModel: LoginViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val diarioViewModel: DiarioViewModel = viewModel()
    val perfilViewModel: PerfilViewmodel = viewModel()
    val mascotaViewModel: MascotaViewModel = viewModel()
    val checkInViewModel: CheckInViewModel = viewModel()
    val acompanamientoViewModel: AcompanamientoViewModel = viewModel()

    // Sincroniza la racha y fecha con el reloj real del teléfono cada vez que la app pasa a primer plano
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                homeViewModel.sincronizarConRelojDispositivo(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val mostrarBarra = rutaActual in listOf(Rutas.INICIO, Rutas.CALENDARIO, Rutas.MASCOTA)

    Scaffold(
        bottomBar = {
            if (mostrarBarra) {
                BarraInferior(navController = navController, rutaActual = rutaActual)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.LOGIN,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable(Rutas.LOGIN) {
                if (loginViewModel.navegarAInicio) {
                    LaunchedEffect(Unit) {
                        homeViewModel.sincronizarConRelojDispositivo(context)
                        irAInicio(navController)
                        loginViewModel.reiniciarNavegacion()
                    }
                }

                LoginScreen(
                    loginViewModel = loginViewModel,
                    onLoginClick = { correoInput, contrasenaInput ->
                        loginViewModel.iniciarSesion(
                            correo = correoInput,
                            contrasena = contrasenaInput
                        )
                    },
                    onRegisterClick = { navController.navigate(Rutas.REGISTRO) },
                    onForgotPasswordClick = {
                        navController.navigate(Rutas.OLVIDO_CONTRASENA)
                    }
                )
            }
            composable(Rutas.OLVIDO_CONTRASENA) {
                val recuperacionViewModel: RecuperacionViewModel = viewModel()
                OlvidoContrasenaScreen(
                    viewModel = recuperacionViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNavigateNext = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Rutas.REGISTRO) {
                val registerViewModel: RegisterViewModel = viewModel()

                if (registerViewModel.navegarAOnboarding) {
                    LaunchedEffect(Unit) {
                        homeViewModel.sincronizarConRelojDispositivo(context)
                        navController.navigate(Rutas.ONBOARDING) {
                            popUpTo(Rutas.LOGIN)
                        }
                        registerViewModel.reiniciarNavegacion()
                    }
                }

                RegisterScreen(
                    onBackClick = { navController.popBackStack() },
                    onLoginClick = { navController.popBackStack() },
                    onCreateAccountClick = { nombre, correo, contrasena, aceptaTerminos ->
                        registerViewModel.registrarUsuario(
                            nombreInput = nombre,
                            correoInput = correo,
                            contrasenaInput = contrasena,
                            aceptaTerminosInput = aceptaTerminos,
                            onExito = {
                                homeViewModel.actualizarNombreUsuario(nombre)
                                perfilViewModel.nombreUsuario = nombre
                                perfilViewModel.correoActual = correo
                                println("¡Registro de usuario exitoso en Firebase!")
                            },
                            onError = { mensajeError ->
                                println("Error en registro: $mensajeError")
                            }
                        )
                    }
                )
            }
            composable(Rutas.ONBOARDING) {
                OnboardingScreen(
                    onBackClick = { navController.popBackStack() },
                    onFinishOnboarding = { irAInicio(navController) }
                )
            }
            composable(Rutas.INICIO) {
                HomeScreen(
                    onAnimoClick = {
                        checkInViewModel.reiniciarCheckIn(homeViewModel.animoSeleccionado)
                        navController.navigate(Rutas.CHECKIN_ANIMO)
                    },
                    onAvatarClick = { navController.navigate(Rutas.PERFIL) },
                    onCompletarRachaClick = {
                        checkInViewModel.reiniciarCheckIn(null)
                        navController.navigate(Rutas.CHECKIN_ANIMO)
                    },
                    onRespiracionClick = { navController.navigate(Rutas.RESPIRACION) },
                    onDiarioClick = { navController.navigate(Rutas.DIARIO) },
                    viewModel = homeViewModel
                )
            }
            composable(Rutas.CALENDARIO) {
                CalendarioScreen(homeViewModel = homeViewModel)
            }
            composable(Rutas.MASCOTA) {
                MascotaScreen(
                    onHablarClick = { navController.navigate(Rutas.CHAT) },
                    onCompletarRachaClick = {
                        checkInViewModel.reiniciarCheckIn(null)
                        navController.navigate(Rutas.CHECKIN_ANIMO)
                    },
                    homeViewModel = homeViewModel,
                    viewModel = mascotaViewModel
                )
            }
            composable(Rutas.CHAT) {
                ChatScreen(
                    onBackClick = { navController.popBackStack() },
                    onSolicitarAcompanamiento = { irASolicitarAcompanamiento(navController, acompanamientoViewModel) },
                    onVerHistorial = { navController.navigate(Rutas.HISTORIAL_ACOMPANAMIENTO) }
                )
            }
            composable(Rutas.RESPIRACION) {
                RespiracionScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Rutas.DIARIO) {
                DiarioScreen(
                    onBackClick = { navController.popBackStack() },
                    viewModel = diarioViewModel
                )
            }
            composable(Rutas.CHECKIN_ANIMO) {
                CheckInAnimoScreen(
                    onCerrar = { navController.popBackStack(Rutas.INICIO, inclusive = false) },
                    onContinuar = { navController.navigate(Rutas.CHECKIN_PAUSA) },
                    diasRacha = homeViewModel.diasRacha,
                    viewModel = checkInViewModel
                )
            }
            composable(Rutas.CHECKIN_PAUSA) {
                PausaActivaScreen(
                    onCerrar = { navController.popBackStack(Rutas.INICIO, inclusive = false) },
                    onContinuar = { navController.navigate(Rutas.CHECKIN_VINCULOS) },
                    diasRacha = homeViewModel.diasRacha,
                    viewModel = checkInViewModel
                )
            }
            composable(Rutas.CHECKIN_VINCULOS) {
                VinculosScreen(
                    onCerrar = { navController.popBackStack(Rutas.INICIO, inclusive = false) },
                    onFinalizar = {
                        val detalle = checkInViewModel.construirRegistroDetallado()
                        homeViewModel.completarRachaHoy(detalle)
                        navController.navigate(Rutas.RACHA) {
                            popUpTo(Rutas.INICIO)
                        }
                    },
                    diasRacha = homeViewModel.diasRacha,
                    viewModel = checkInViewModel
                )
            }
            composable(Rutas.RACHA) {
                RachaScreen(
                    diasRacha = homeViewModel.diasRacha,
                    onVolver = {
                        navController.popBackStack(
                            Rutas.INICIO,
                            inclusive = false
                        )
                    }
                )
            }

            // --- FLUJO DE PERFIL ---
            composable(Rutas.PERFIL) {
                PerfilScreen(
                    viewModel = perfilViewModel,
                    onBack = { navController.popBackStack() },
                    onIrACambiarCorreo = { navController.navigate(Rutas.CAMBIAR_CORREO) },
                    onIrAMisMetas = { navController.navigate(Rutas.MIS_METAS) },
                    onIrAEliminarCuenta = { navController.navigate(Rutas.ELIMINAR_CUENTA) },
                    onIrASolicitarAcompanamiento = { irASolicitarAcompanamiento(navController, acompanamientoViewModel) },
                    onIrAAutorizarHistorial = { navController.navigate(Rutas.AUTORIZAR_HISTORIAL) },
                    onIrAHistorialAcompanamiento = { navController.navigate(Rutas.HISTORIAL_ACOMPANAMIENTO) },
                    onCerrarSesion = {
                        loginViewModel.reiniciarNavegacion()
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Rutas.CAMBIAR_CORREO) {
                CambiarCorreoScreen(
                    viewModel = perfilViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Rutas.MIS_METAS) {
                MisMetasScreen(
                    viewModel = perfilViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            // --- FLUJO DE ACOMPAÑAMIENTO ---
            composable(Rutas.SOLICITAR_ACOMPANAMIENTO) {
                SolicitarAcompanamientoScreen(
                    viewModel = acompanamientoViewModel,
                    onBack = { navController.popBackStack() },
                    onGestionarAutorizacion = { navController.navigate(Rutas.AUTORIZAR_HISTORIAL) }
                )
            }
            composable(Rutas.HISTORIAL_ACOMPANAMIENTO) {
                HistorialAcompanamientoScreen(
                    viewModel = acompanamientoViewModel,
                    onBack = { navController.popBackStack() },
                    onVerConversacion = { id -> navController.navigate(Rutas.detalleConversacion(id)) },
                    onIniciarConversacion = {
                        navController.navigate(Rutas.CHAT) {
                            popUpTo(Rutas.HISTORIAL_ACOMPANAMIENTO) { inclusive = true }
                        }
                    },
                    onSolicitarAcompanamiento = { irASolicitarAcompanamiento(navController, acompanamientoViewModel) },
                    onGestionarAutorizacion = { navController.navigate(Rutas.AUTORIZAR_HISTORIAL) }
                )
            }
            composable(
                route = Rutas.DETALLE_CONVERSACION,
                arguments = listOf(navArgument("sesionId") { type = NavType.StringType })
            ) { entrada ->
                DetalleConversacionScreen(
                    viewModel = acompanamientoViewModel,
                    sesionId = entrada.arguments?.getString("sesionId").orEmpty(),
                    nombreUsuario = homeViewModel.nombreUsuario,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Rutas.AUTORIZAR_HISTORIAL) {
                AutorizarHistorialScreen(
                    viewModel = acompanamientoViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Rutas.ELIMINAR_CUENTA) {
                EliminarCuentaScreen(
                    viewModel = perfilViewModel,
                    onBack = { navController.popBackStack() },
                    onCuentaEliminadaALogin = {
                        loginViewModel.reiniciarNavegacion()
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

// El formulario se limpia al entrar desde fuera (y no al volver de "Autorizar historial")
private fun irASolicitarAcompanamiento(
    navController: NavHostController,
    acompanamientoViewModel: AcompanamientoViewModel
) {
    acompanamientoViewModel.reiniciarFormulario()
    navController.navigate(Rutas.SOLICITAR_ACOMPANAMIENTO)
}

private fun irAInicio(navController: NavHostController) {
    navController.navigate(Rutas.INICIO) {
        popUpTo(Rutas.LOGIN) { inclusive = true }
    }
}

@Composable
fun BarraInferior(navController: NavHostController, rutaActual: String?) {
    NavigationBar(containerColor = Color.White) {
        itemsBarra.forEach { item ->
            NavigationBarItem(
                selected = rutaActual == item.ruta,
                onClick = {
                    if (rutaActual != item.ruta) {
                        navController.navigate(item.ruta) {
                            popUpTo(Rutas.INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icono, contentDescription = item.titulo) },
                label = { Text(item.titulo, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VerdeLumi,
                    selectedTextColor = VerdeLumi,
                    indicatorColor = VerdeClaro,
                    unselectedIconColor = TextoGris,
                    unselectedTextColor = TextoGris
                )
            )
        }
    }
}