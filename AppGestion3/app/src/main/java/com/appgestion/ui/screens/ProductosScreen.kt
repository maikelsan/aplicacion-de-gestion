package com.appgestion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.room.Room
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import com.appgestion.data.local.AppDatabase
import com.appgestion.data.local.entity.ProductoEntity
import com.appgestion.data.repository.ProductoRepository

private val VerdeProductos = Color(0xFF16A34A)
private val AzulProductos = Color(0xFF172554)

@Composable
fun ProductosScreen() {

    val context = LocalContext.current

    val database = remember {
        AppDatabase.getDatabase(context)
    }

    val repository = remember {
        ProductoRepository(database.productoDao())
    }

    val productos by repository.obtenerProductos()
        .collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    var busqueda by remember { mutableStateOf("") }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var productoEditar by remember {
        mutableStateOf<ProductoEntity?>(null)
    }
    var productoEliminar by remember {
        mutableStateOf<ProductoEntity?>(null)
    }

    val productosFiltrados = productos.filter {
        it.nombre.contains(busqueda, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Inventario",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = AzulProductos
        )

        Text(
            text = "Productos guardados en Room",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar producto") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                productoEditar = null
                mostrarFormulario = true
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeProductos
            )
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("AGREGAR PRODUCTO")
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Productos registrados: ${productos.size}",
            fontWeight = FontWeight.Bold,
            color = AzulProductos
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (productosFiltrados.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (busqueda.isBlank())
                        "Todavía no hay productos registrados"
                    else
                        "No se encontraron productos",
                    color = Color.Gray
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = productosFiltrados,
                    key = { it.id }
                ) { producto ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    producto.nombre,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulProductos
                                )

                                Text(
                                    producto.descripcion,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                                Text(
                                    "Precio: $${producto.precio.toLong()}",
                                    color = VerdeProductos
                                )

                                Text(
                                    "Stock: ${producto.stock} unidades",
                                    color = if (producto.stock <= 5)
                                        Color.Red
                                    else
                                        Color.Gray,
                                    fontSize = 12.sp
                                )
                            }

                            IconButton(
                                onClick = {
                                    productoEditar = producto
                                    mostrarFormulario = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = AzulProductos
                                )
                            }

                            IconButton(
                                onClick = {
                                    productoEliminar = producto
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {

        FormularioProductoRoom(
            producto = productoEditar,
            onCerrar = {
                mostrarFormulario = false
                productoEditar = null
            },
            onGuardar = { nombre, descripcion, precio, stock ->

                scope.launch {

                    if (productoEditar == null) {

                        repository.insertar(
                            ProductoEntity(
                                nombre = nombre,
                                descripcion = descripcion,
                                precio = precio,
                                stock = stock
                            )
                        )

                    } else {

                        repository.actualizar(
                            ProductoEntity(
                                id = productoEditar!!.id,
                                nombre = nombre,
                                descripcion = descripcion,
                                precio = precio,
                                stock = stock
                            )
                        )
                    }

                    mostrarFormulario = false
                    productoEditar = null
                }
            }
        )
    }

    productoEliminar?.let { producto ->

        AlertDialog(
            onDismissRequest = {
                productoEliminar = null
            },
            title = {
                Text("Eliminar producto")
            },
            text = {
                Text("¿Deseas eliminar ${producto.nombre}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            repository.eliminar(producto)
                            productoEliminar = null
                        }
                    }
                ) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        productoEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun FormularioProductoRoom(
    producto: ProductoEntity?,
    onCerrar: () -> Unit,
    onGuardar: (
        String,
        String,
        Double,
        Int
    ) -> Unit
) {

    var nombre by remember(producto) {
        mutableStateOf(producto?.nombre ?: "")
    }

    var descripcion by remember(producto) {
        mutableStateOf(producto?.descripcion ?: "")
    }

    var precio by remember(producto) {
        mutableStateOf(producto?.precio?.toString() ?: "")
    }

    var stock by remember(producto) {
        mutableStateOf(producto?.stock?.toString() ?: "")
    }

    var error by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onCerrar,

        title = {
            Text(
                if (producto == null)
                    "Nuevo producto"
                else
                    "Editar producto"
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        error = ""
                    },
                    label = { Text("Nombre") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        error = ""
                    },
                    label = { Text("Descripción") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = precio,
                    onValueChange = {
                        precio = it
                        error = ""
                    },
                    label = { Text("Precio") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = stock,
                    onValueChange = {
                        stock = it
                        error = ""
                    },
                    label = { Text("Stock") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )

                if (error.isNotEmpty()) {
                    Text(
                        error,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    val precioNumero = precio.toDoubleOrNull()
                    val stockNumero = stock.toIntOrNull()

                    error = when {

                        nombre.isBlank() ->
                            "Ingresa el nombre"

                        descripcion.isBlank() ->
                            "Ingresa la descripción"

                        precioNumero == null || precioNumero <= 0 ->
                            "Ingresa un precio válido"

                        stockNumero == null || stockNumero < 0 ->
                            "Ingresa un stock válido"

                        else -> ""
                    }

                    if (error.isEmpty()) {
                        onGuardar(
                            nombre.trim(),
                            descripcion.trim(),
                            precioNumero!!,
                            stockNumero!!
                        )
                    }
                }
            ) {
                Text(
                    "Guardar",
                    color = VerdeProductos
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}