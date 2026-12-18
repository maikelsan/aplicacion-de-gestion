package com.appgestion.data.remote

import retrofit2.http.*
data class ProductoRemoto(
    val id: Long? = null,
    val nombre: String,
    val precio: Double,
    val stock: Int
)

interface ProductoApiService {

    @GET("productos")
    suspend fun obtenerProductos(): List<ProductoRemoto>

    @POST("productos")
    suspend fun crearProducto(@Body producto: ProductoRemoto): ProductoRemoto

    @PUT("productos/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: Long,
        @Body producto: ProductoRemoto
    ): ProductoRemoto

    @DELETE("productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long)
}