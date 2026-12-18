package com.appgestion.data.repository

import com.appgestion.data.local.dao.ProductoDao
import com.appgestion.data.local.entity.ProductoEntity

class ProductoRepository(
    private val productoDao: ProductoDao
) {

    fun obtenerProductos() =
        productoDao.obtenerProductos()

    suspend fun insertar(producto: ProductoEntity) {
        productoDao.insertarProducto(producto)
    }

    suspend fun actualizar(producto: ProductoEntity) {
        productoDao.actualizarProducto(producto)
    }

    suspend fun eliminar(producto: ProductoEntity) {
        productoDao.eliminarProducto(producto)
    }
}