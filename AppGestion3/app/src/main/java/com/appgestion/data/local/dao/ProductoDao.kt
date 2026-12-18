package com.appgestion.data.local.dao

import androidx.room.*
import com.appgestion.data.local.entity.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY id DESC")
    fun obtenerProductos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerProductoPorId(
        id: Int
    ): ProductoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarProducto(
        producto: ProductoEntity
    )

    @Update
    suspend fun actualizarProducto(
        producto: ProductoEntity
    )

    @Delete
    suspend fun eliminarProducto(
        producto: ProductoEntity
    )
}