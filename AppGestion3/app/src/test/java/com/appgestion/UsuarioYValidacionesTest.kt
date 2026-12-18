package com.appgestion

import com.appgestion.model.Usuario
import com.appgestion.viewmodel.AuthViewModel
import org.junit.Assert.*
import org.junit.Test

class UsuarioYValidacionesTest {

    // 1. Prueba de los 4 roles (POO: herencia y polimorfismo)
    @Test
    fun `admin tiene permiso para eliminar y editar`() {
        val admin = Usuario.Admin("1", "Juan", "admin@app.cl")
        assertEquals("Administrador", admin.rolNombre())
        assertTrue(admin.puedeEliminar())
        assertTrue(admin.puedeEditar())
    }

    @Test
    fun `gerente puede editar pero no eliminar`() {
        val gerente = Usuario.Gerente("2", "Ana", "gerente@app.cl")
        assertEquals("Gerente", gerente.rolNombre())
        assertTrue(gerente.puedeEditar())
        assertFalse(gerente.puedeEliminar())
    }

    @Test
    fun `vendedor no puede editar ni eliminar`() {
        val vendedor = Usuario.Vendedor("3", "Luis", "vendedor@app.cl")
        assertEquals("Vendedor", vendedor.rolNombre())
        assertFalse(vendedor.puedeEditar())
        assertFalse(vendedor.puedeEliminar())
    }

    @Test
    fun `cliente solo puede ver catalogo`() {
        val cliente = Usuario.Cliente("4", "Sofía", "cliente@app.cl")
        assertEquals("Cliente", cliente.rolNombre())
        assertEquals(listOf("VER_CATALOGO"), cliente.permisos())
        assertFalse(cliente.puedeEliminar())
    }

    // 2. Pruebas del AuthViewModel (Login)
    @Test
    fun `login falla si el correo esta vacio`() {
        val viewModel = AuthViewModel()
        viewModel.onEmailChange("")
        viewModel.onPasswordChange("123456")
        viewModel.iniciarSesion()

        val state = viewModel.uiState.value
        assertFalse(state.loginExitoso)
        assertNotNull(state.emailError)
    }

    @Test
    fun `login falla si la contrasena es muy corta`() {
        val viewModel = AuthViewModel()
        viewModel.onEmailChange("correo@ejemplo.cl")
        viewModel.onPasswordChange("123")
        viewModel.iniciarSesion()

        val state = viewModel.uiState.value
        assertFalse(state.loginExitoso)
        assertNotNull(state.passwordError)
    }
}