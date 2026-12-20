package cl.duoc.proyectopv.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cl.duoc.proyectopv.PedidoNotificacionService
import cl.duoc.proyectopv.PedidosContentProvider
import cl.duoc.proyectopv.RedBroadcastReceiver
import cl.duoc.proyectopv.RepartidoresActivity
import cl.duoc.proyectopv.data.PizzeriaRepositorio
import cl.duoc.proyectopv.model.Pedido
import cl.duoc.proyectopv.viewmodel.PizzeriaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPizzeriaScreen(
    viewModel: PizzeriaViewModel,
    cerrarSesion: () -> Unit = {}
) {
    val context = LocalContext.current
    var menuExpandido by remember { mutableStateOf(false) }
    var mostrarDialogoNuevo by remember { mutableStateOf(false) }
    val permisoPendiente = remember { mutableStateOf<Pair<Int, String>?>(null) }

    val launcherPermisoNotificaciones = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val pendiente = permisoPendiente.value
        permisoPendiente.value = null
        if (concedido && pendiente != null) {
            PedidoNotificacionService.lanzarNotificacion(
                context = context,
                pedidoId = pendiente.first,
                titulo = "Pizzería La Locura",
                estadoPedido = pendiente.second
            )
        }
    }

    fun notificarEstadoPedido(pedidoId: Int, estado: String) {
        val necesitaPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED

        if (necesitaPermiso) {
            permisoPendiente.value = pedidoId to estado
            launcherPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }

        PedidoNotificacionService.lanzarNotificacion(
            context = context,
            pedidoId = pedidoId,
            titulo = "Pizzería La Locura",
            estadoPedido = estado
        )
    }

    val receiver = remember {
        RedBroadcastReceiver { estadoRed ->
            viewModel.actualizarMensajeRed(estadoRed)
        }
    }

    DisposableEffect(context) {
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        context.registerReceiver(receiver, filtro)
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pizzería La Locura") },
                actions = {
                    IconButton(onClick = { menuExpandido = true }) {
                        Text(text = "⋮", fontSize = 20.sp)
                    }

                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = { menuExpandido = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pedidos (CRUD)") },
                            leadingIcon = { Text("📋") },
                            onClick = {
                                menuExpandido = false
                                viewModel.cargarSeccion("Pedidos", "Cargando pedidos...")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Productos") },
                            leadingIcon = { Text("🍕") },
                            onClick = {
                                menuExpandido = false
                                viewModel.cargarSeccion("Productos", "Cargando productos...")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Historial") },
                            leadingIcon = { Text("🕒") },
                            onClick = {
                                menuExpandido = false
                                viewModel.cargarSeccion("Historial", "Cargando historial...")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Repartidores") },
                            leadingIcon = { Text("🛵") },
                            onClick = {
                                menuExpandido = false
                                abrirSeguimientoRepartidores(
                                    context = context,
                                    resumenPedido = "Sección actual: ${viewModel.seccionActual}"
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Leer ContentProvider") },
                            leadingIcon = { Text("🗄️") },
                            onClick = {
                                menuExpandido = false
                                val pedidosProvider = leerPedidosDesdeProvider(context)
                                viewModel.cargarPedidosDesdeProvider(pedidosProvider)
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LogoPizzeria(alto = 64.dp)

            Text(
                text = "Sección: ${viewModel.seccionActual}",
                fontSize = 22.sp,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = viewModel.mensajeEstado,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { mostrarDialogoNuevo = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Nuevo pedido")
                }

                OutlinedButton(
                    onClick = { viewModel.alternarVisibilidad() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (viewModel.contenidoVisible) "Ocultar lista" else "Mostrar lista")
                }
            }

            if (viewModel.seccionActual == "Pedidos") {
                val estadosFiltro = listOf("Todos", "En preparación", "En camino", "Entregado")

                OutlinedTextField(
                    value = viewModel.textoBusqueda,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    label = { Text("Buscar por ID, pizza, usuario o estado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(estadosFiltro) { estado ->
                        FilterChip(
                            selected = viewModel.filtroEstado == estado,
                            onClick = { viewModel.actualizarFiltroEstado(estado) },
                            label = { Text(estado) }
                        )
                    }
                }
            }

            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = viewModel.mensajeEstado)
                    }
                }
            }

            AnimatedVisibility(
                visible = !viewModel.isLoading && viewModel.contenidoVisible,
                enter = fadeIn(animationSpec = tween(durationMillis = 450)),
                exit = fadeOut(animationSpec = tween(durationMillis = 350)),
                modifier = Modifier.weight(1f)
            ) {
                if (viewModel.seccionActual == "Pedidos") {
                    if (viewModel.pedidosFiltrados.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No hay pedidos que coincidan con el filtro.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(viewModel.pedidosFiltrados, key = { it.id }) { pedido ->
                                PedidoCrudCard(
                                    pedido = pedido,
                                    onCambiarEstado = { nuevoEstado ->
                                        viewModel.cambiarEstadoPedido(pedido.id, nuevoEstado)
                                        notificarEstadoPedido(pedido.id, nuevoEstado)
                                    },
                                    onEliminar = {
                                        viewModel.eliminarPedido(pedido.id)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(viewModel.elementosActuales) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = if (viewModel.seccionActual == "Historial") "🕒" else "🍕")
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = item)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = cerrarSesion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio de sesión")
            }
        }
    }

    if (mostrarDialogoNuevo) {
        NuevoPedidoDialog(
            onDismiss = { mostrarDialogoNuevo = false },
            onConfirmar = { correo, pizzaIndex, preferencias ->
                val catalogo = PizzeriaRepositorio.obtenerProductos()
                val pizzaElegida = catalogo.getOrNull(pizzaIndex) ?: catalogo.first()
                val idPrevioMax = PizzeriaRepositorio.obtenerPedidos().maxOfOrNull { it.id } ?: 0

                viewModel.crearPedido(
                    correoUsuario = correo,
                    pizza = pizzaElegida,
                    preferenciasEntrega = preferencias
                )

                val nuevoPedido = PizzeriaRepositorio.obtenerPedidos()
                    .firstOrNull { it.id > idPrevioMax }
                if (nuevoPedido != null) {
                    notificarEstadoPedido(nuevoPedido.id, nuevoPedido.estado)
                }

                mostrarDialogoNuevo = false
            }
        )
    }
}

@Composable
private fun PedidoCrudCard(
    pedido: Pedido,
    onCambiarEstado: (String) -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Pedido #${pedido.id} — ${pedido.pizza.nombre} (${pedido.pizza.tamano})",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Usuario: ${pedido.nombreUsuario} (${pedido.correoUsuario})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Entrega: ${pedido.preferenciasEntrega} • Estado: ${pedido.estado}",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (pedido.estado != "En camino") {
                    OutlinedButton(
                        onClick = { onCambiarEstado("En camino") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("En camino", fontSize = 12.sp)
                    }
                }
                if (pedido.estado != "Entregado") {
                    Button(
                        onClick = { onCambiarEstado("Entregado") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Entregar", fontSize = 12.sp)
                    }
                }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun NuevoPedidoDialog(
    onDismiss: () -> Unit,
    onConfirmar: (correo: String, pizzaIndex: Int, preferencias: String) -> Unit
) {
    val catalogo = remember { PizzeriaRepositorio.obtenerProductos() }
    var correo by remember { mutableStateOf("ana@duoc.cl") }
    var preferencias by remember { mutableStateOf("Delivery Quillota") }
    var pizzaSeleccionada by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear nuevo pedido") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo usuario registrado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = preferencias,
                    onValueChange = { preferencias = it },
                    label = { Text("Preferencias de entrega") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Selecciona pizza:",
                    style = MaterialTheme.typography.labelMedium
                )
                catalogo.forEachIndexed { index, pizza ->
                    FilterChip(
                        selected = pizzaSeleccionada == index,
                        onClick = { pizzaSeleccionada = index },
                        label = { Text("${pizza.nombre} ($${pizza.precio})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(correo, pizzaSeleccionada, preferencias) }
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private val previewPizzeriaViewModel = PizzeriaViewModel()

@Preview(showBackground = true)
@Composable
fun MenuPizzeriaScreenPreview() {
    MenuPizzeriaScreen(viewModel = previewPizzeriaViewModel)
}

fun abrirSeguimientoRepartidores(context: Context, resumenPedido: String) {
    val intent = Intent(context, RepartidoresActivity::class.java).apply {
        putExtra("EXTRA_PEDIDO", resumenPedido)
    }
    context.startActivity(intent)
}

fun leerPedidosDesdeProvider(context: Context): List<String> {
    val resultado = mutableListOf<String>()
    val cursor = context.contentResolver.query(
        PedidosContentProvider.CONTENT_URI,
        arrayOf("id", "detalle", "estado"),
        null,
        null,
        null
    )

    cursor?.use {
        val idxId = it.getColumnIndexOrThrow("id")
        val idxDetalle = it.getColumnIndexOrThrow("detalle")
        val idxEstado = it.getColumnIndexOrThrow("estado")

        while (it.moveToNext()) {
            val id = it.getInt(idxId)
            val detalle = it.getString(idxDetalle)
            val estado = it.getString(idxEstado)
            resultado.add("#$id - $detalle ($estado)")
        }
    }
    return resultado
}
