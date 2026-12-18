package com.appgestion.ui.screens

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.appgestion.model.Usuario
import com.appgestion.native.VibracionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    usuarioActual: Usuario,
    onGuardar: (nuevoNombre: String, nuevoEmail: String) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf(usuarioActual.nombre) }
    var email by remember { mutableStateOf(usuarioActual.email) }
    var guardado by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var fotoPerfil by remember { mutableStateOf<Bitmap?>(null) }

    // Abre la cámara y guarda la foto tomada
    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoPerfil = bitmap
            VibracionHelper.vibrar(context, 80)
        }
    }

    // Pide permiso de cámara antes de abrirla
    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            camaraLauncher.launch(null)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (fotoPerfil != null) {
                Image(
                    bitmap = fotoPerfil!!.asImageBitmap(),
                    contentDescription = "Foto de perfil",
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Perfil",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(80.dp)
                )
            }

            TextButton(onClick = { permisoCamaraLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Tomar foto de perfil")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Rol: ${usuarioActual.rolNombre()}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF172554)
            )

            Text(
                text = "Permisos: ${usuarioActual.permisos().joinToString(", ")}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    guardado = false
                },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    guardado = false
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (nombre.isNotBlank() && email.isNotBlank()) {
                        onGuardar(nombre, email)
                        guardado = true
                        VibracionHelper.vibrar(context)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("GUARDAR CAMBIOS")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animación funcional que pide la pauta
            AnimatedVisibility(visible = guardado) {
                Text(
                    text = "Perfil actualizado correctamente",
                    color = Color(0xFF16A34A),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}