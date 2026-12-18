package com.appgestion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.appgestion.model.Usuario
import com.appgestion.ui.screens.DashboardScreen
import com.appgestion.ui.screens.PerfilScreen
import com.appgestion.ui.screens.RecuperarPasswordScreen
import com.appgestion.ui.screens.RegistroScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                NavegacionApp()
            }
        }
    }
}

@Composable
fun NavegacionApp() {

    var pantalla by remember {
        mutableStateOf("login")
    }

    // Usuario actual (con sus roles y permisos de POO)
    var usuarioActual: Usuario by remember {
        mutableStateOf(Usuario.Admin("1", "Juan Pérez", "admin@appgestion.cl"))
    }

    // AnimatedContent hace que el cambio entre pantallas tenga una transición suave
    AnimatedContent(
        targetState = pantalla,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "navegacion"
    ) { pantallaActual ->

        when (pantallaActual) {

            "login" -> PantallaLogin(
                onRegistro = {
                    pantalla = "registro"
                },
                onRecuperar = {
                    pantalla = "recuperar"
                },
                onLogin = {
                    pantalla = "dashboard"
                }
            )

            "registro" -> RegistroScreen(
                onVolverLogin = {
                    pantalla = "login"
                }
            )

            "recuperar" -> RecuperarPasswordScreen(
                onVolverLogin = {
                    pantalla = "login"
                }
            )

            "dashboard" -> DashboardScreen(
                onCerrarSesion = {
                    pantalla = "login"
                },
                onEditarPerfil = {
                    pantalla = "perfil"
                }
            )

            "perfil" -> PerfilScreen(
                usuarioActual = usuarioActual,
                onGuardar = { nuevoNombre, nuevoEmail ->
                    // Mantiene el mismo rol y actualiza el nombre y correo
                    usuarioActual = when (usuarioActual) {
                        is Usuario.Admin -> Usuario.Admin(usuarioActual.id, nuevoNombre, nuevoEmail)
                        is Usuario.Gerente -> Usuario.Gerente(usuarioActual.id, nuevoNombre, nuevoEmail)
                        is Usuario.Vendedor -> Usuario.Vendedor(usuarioActual.id, nuevoNombre, nuevoEmail)
                        is Usuario.Cliente -> Usuario.Cliente(usuarioActual.id, nuevoNombre, nuevoEmail)
                    }
                },
                onVolver = {
                    pantalla = "dashboard"
                }
            )
        }
    }
}