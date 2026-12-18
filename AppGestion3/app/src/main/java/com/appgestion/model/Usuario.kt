package com.appgestion.model

sealed class Usuario(
    val id: String,
    val nombre: String,
    val email: String
) {
    abstract fun rolNombre(): String
    abstract fun permisos(): List<String>

    fun puedeEliminar(): Boolean = permisos().contains("ELIMINAR")
    fun puedeEditar(): Boolean = permisos().contains("EDITAR")

    class Admin(id: String, nombre: String, email: String) : Usuario(id, nombre, email) {
        override fun rolNombre() = "Administrador"
        override fun permisos() = listOf("VER", "CREAR", "EDITAR", "ELIMINAR", "GESTIONAR_USUARIOS")
    }

    class Gerente(id: String, nombre: String, email: String) : Usuario(id, nombre, email) {
        override fun rolNombre() = "Gerente"
        override fun permisos() = listOf("VER", "CREAR", "EDITAR", "VER_REPORTES")
    }

    class Vendedor(id: String, nombre: String, email: String) : Usuario(id, nombre, email) {
        override fun rolNombre() = "Vendedor"
        override fun permisos() = listOf("VER", "REGISTRAR_VENTA")
    }

    class Cliente(id: String, nombre: String, email: String) : Usuario(id, nombre, email) {
        override fun rolNombre() = "Cliente"
        override fun permisos() = listOf("VER_CATALOGO")
    }
}