package com.appgestion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VerdeRegistro = Color(0xFF16A34A)
private val AzulRegistro = Color(0xFF172554)

@Composable
fun RegistroScreen(
    onVolverLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Crear cuenta",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = AzulRegistro
        )

        Text(
            text = "Completa tus datos para registrarte",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                mensaje = ""
            },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                mensaje = ""
            },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                mensaje = ""
            },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = {
                confirmarPassword = it
                mensaje = ""
            },
            label = { Text("Confirmar contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = if (esError) Color.Red else VerdeRegistro,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Button(
            onClick = {
                when {
                    nombre.isBlank() -> {
                        mensaje = "Ingresa tu nombre completo"
                        esError = true
                    }

                    correo.isBlank() -> {
                        mensaje = "Ingresa tu correo"
                        esError = true
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(correo).matches() -> {
                        mensaje = "El correo no es válido"
                        esError = true
                    }

                    password.length < 8 -> {
                        mensaje = "La contraseña debe tener al menos 8 caracteres"
                        esError = true
                    }

                    confirmarPassword != password -> {
                        mensaje = "Las contraseñas no coinciden"
                        esError = true
                    }

                    else -> {
                        mensaje = "Formulario validado correctamente"
                        esError = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeRegistro
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("CREAR CUENTA")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onVolverLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Ya tengo una cuenta - Iniciar sesión",
                color = AzulRegistro
            )
        }
    }
}