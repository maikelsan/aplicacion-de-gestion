package com.appgestion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.appgestion.data.local.entity.ProductoEntity
import com.appgestion.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductoUiState(
    val productos: List<ProductoEntity> = emptyList(),
    val nombre: String = "",
    val precio: String = "",
    val stock: String = "",
    val nombreError: String? = null,
    val precioError: String? = null,
    val stockError: String? = null,
    val mensaje: String? = null
)

class ProductoViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductoUiState())
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    fun onNombreChange(valor: String) {
        _uiState.value = _uiState.value.copy(nombre = valor, nombreError = null)
    }

    fun onPrecioChange(valor: String) {
        _uiState.value = _uiState.value.copy(precio = valor, precioError = null)
    }

    fun onStockChange(valor: String) {
        _uiState.value = _uiState.value.copy(stock = valor, stockError = null)
    }

    // Valida el formulario de producto antes de guardar
    fun validarCampos(): Boolean {
        val state = _uiState.value
        var valido = true
        var errorNombre: String? = null
        var errorPrecio: String? = null
        var errorStock: String? = null

        if (state.nombre.isBlank()) {
            errorNombre = "El nombre no puede estar vacío"
            valido = false
        }

        val precioNum = state.precio.toDoubleOrNull()
        if (precioNum == null || precioNum <= 0) {
            errorPrecio = "Ingresa un precio mayor a 0"
            valido = false
        }

        val stockNum = state.stock.toIntOrNull()
        if (stockNum == null || stockNum < 0) {
            errorStock = "El stock debe ser 0 o mayor"
            valido = false
        }

        _uiState.value = state.copy(
            nombreError = errorNombre,
            precioError = errorPrecio,
            stockError = errorStock
        )
        return valido
    }

    fun limpiarMensaje() {
        _uiState.value = _uiState.value.copy(mensaje = null)
    }

    // Nota: aquí llamas a tus funciones reales de ProductoRepository
    // según cómo estén nombradas en tu archivo.
    fun guardarProducto(onGuardar: suspend () -> Unit) {
        if (!validarCampos()) return
        viewModelScope.launch {
            try {
                onGuardar()
                _uiState.value = _uiState.value.copy(
                    nombre = "",
                    precio = "",
                    stock = "",
                    mensaje = "Producto guardado correctamente"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensaje = "Error al guardar: ${e.message}"
                )
            }
        }
    }
}