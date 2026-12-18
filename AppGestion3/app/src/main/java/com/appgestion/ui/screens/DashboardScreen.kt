package com.appgestion.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulDashboard = Color(0xFF172554)
private val VerdeDashboard = Color(0xFF16A34A)
private val FondoDashboard = Color(0xFFF1F5F9)

@Composable
fun DashboardScreen(
    onCerrarSesion: () -> Unit,
    onEditarPerfil: () -> Unit
) {

    var seccion by remember { mutableStateOf("Inicio") }

    Scaffold(
        containerColor = FondoDashboard,

        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {

                NavigationBarItem(
                    selected = seccion == "Inicio",
                    onClick = { seccion = "Inicio" },
                    icon = {
                        Icon(Icons.Default.Home, null)
                    },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = seccion == "Productos",
                    onClick = { seccion = "Productos" },
                    icon = {
                        Icon(Icons.Default.Inventory2, null)
                    },
                    label = { Text("Productos") }
                )

                NavigationBarItem(
                    selected = seccion == "Ventas",
                    onClick = { seccion = "Ventas" },
                    icon = {
                        Icon(Icons.Default.ShoppingCart, null)
                    },
                    label = { Text("Ventas") }
                )

                NavigationBarItem(
                    selected = seccion == "Perfil",
                    onClick = { seccion = "Perfil" },
                    icon = {
                        Icon(Icons.Default.Person, null)
                    },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { padding ->

        AnimatedContent(
            targetState = seccion,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            label = "Cambio de seccion"
        ) { pantalla ->

            when (pantalla) {

                "Inicio" -> InicioDashboard(
                    onIrProductos = {
                        seccion = "Productos"
                    },
                    onIrVentas = {
                        seccion = "Ventas"
                    }
                )

                "Productos" -> ProductosScreen()


                "Ventas" -> SeccionInformativa(
                    titulo = "Ventas",
                    descripcion = "Aquí registraremos y consultaremos las ventas."
                )

                "Perfil" -> PerfilDashboard(
                    onCerrarSesion = onCerrarSesion,
                    onEditarPerfil = onEditarPerfil
                )
            }
        }
    }
}

@Composable
fun InicioDashboard(
    onIrProductos: () -> Unit,
    onIrVentas: () -> Unit
) {
    var valorDolar by remember { mutableStateOf("Cargando...") }

    LaunchedEffect(Unit) {
        try {
            val respuesta = com.appgestion.data.remote.ExternalApiClient.api.obtenerDolar()
            val valor = respuesta.serie.firstOrNull()?.valor
            valorDolar = if (valor != null) "$${valor} CLP" else "No disponible"
        } catch (e: Exception) {
            valorDolar = "Sin conexión"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoDashboard)
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    text = "¡Hola!",
                    color = Color.Gray,
                    fontSize = 16.sp
                )

                Text(
                    text = "Bienvenido a AppGestión",
                    color = AzulDashboard,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Usuario",
                tint = VerdeDashboard,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Resumen general",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = AzulDashboard
        )
        Spacer(modifier = Modifier.height(12.dp))

        TarjetaEstadistica(
            titulo = "Dólar hoy (API Externa)",
            valor = valorDolar,
            icono = Icons.Default.AttachMoney,
            color = Color(0xFF0284C7),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            TarjetaEstadistica(
                titulo = "Productos",
                valor = "120",
                icono = Icons.Default.Inventory2,
                color = AzulDashboard,
                modifier = Modifier.weight(1f)
            )

            TarjetaEstadistica(
                titulo = "Ventas",
                valor = "35",
                icono = Icons.Default.ShoppingCart,
                color = VerdeDashboard,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TarjetaEstadistica(
            titulo = "Productos con bajo stock",
            valor = "8",
            icono = Icons.Default.Warning,
            color = Color(0xFFEA580C),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Accesos rápidos",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = AzulDashboard
        )

        Spacer(modifier = Modifier.height(15.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Button(
                    onClick = onIrProductos,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeDashboard
                    )
                ) {
                    Icon(Icons.Default.Inventory2, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Administrar productos")
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onIrVentas,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ShoppingCart, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Consultar ventas")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFDCFCE7)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = VerdeDashboard
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Recuerda revisar los productos con bajo stock.",
                    color = AzulDashboard,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun TarjetaEstadistica(
    titulo: String,
    valor: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Spacer(modifier = Modifier.height(12.dp))
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = valor,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = AzulDashboard
            )

            Text(
                text = titulo,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SeccionInformativa(
    titulo: String,
    descripcion: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = titulo,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AzulDashboard
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = descripcion,
            color = Color.Gray
        )
    }
}

@Composable
fun PerfilDashboard(
    onCerrarSesion: () -> Unit,
    onEditarPerfil: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Icon(
            Icons.Default.AccountCircle,
            contentDescription = null,
            tint = VerdeDashboard,
            modifier = Modifier.size(90.dp)
        )

        Text(
            text = "Mi perfil",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = AzulDashboard
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Usuario de AppGestión",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = onEditarPerfil,
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeDashboard
            )
        ) {
            Icon(Icons.Default.Edit, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Editar perfil")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onCerrarSesion,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626)
            )
        ) {
            Icon(Icons.Default.Logout, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar sesión")
        }
    }
}