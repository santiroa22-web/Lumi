package com.udistrital.lumi

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.udistrital.lumi.model.navigation.LumiApp
import com.udistrital.lumi.model.notificaciones.NotificacionesLumi
import com.udistrital.lumi.model.theme.LumiTheme

class MainActivity : ComponentActivity() {

    // Android 13+ exige pedir permiso para mostrar notificaciones
    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificacionesLumi.crearCanal(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificacionesLumi.tienePermiso(this)
        ) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            LumiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Llamamos directamente al grafo de navegación principal de la app
                    LumiApp()
                }
            }
        }
    }
}