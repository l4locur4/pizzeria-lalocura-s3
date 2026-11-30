package cl.duoc.proyectopv.screen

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.proyectopv.viewmodel.PizzeriaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPizzeriaScreen(
    viewModel: PizzeriaViewModel,
    cerrarSesion: () -> Unit = {}
) {
    var menuExpandido by remember { mutableStateOf(false) }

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
                            text = { Text("Clientes") },
                            leadingIcon = { Text("👤") },
                            onClick = {
                                menuExpandido = false
                                viewModel.cargarSeccion("Clientes", "Cargando clientes...")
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
                            text = { Text("Pedidos") },
                            leadingIcon = { Text("📋") },
                            onClick = {
                                menuExpandido = false
                                viewModel.cargarSeccion("Pedidos", "Cargando pedidos...")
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LogoPizzeria(alto = 72.dp)

            Text(
                text = "Sección: ${viewModel.seccionActual}",
                fontSize = 24.sp,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = viewModel.mensajeEstado,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.generarResumen() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Generar resumen")
                }

                OutlinedButton(
                    onClick = { viewModel.alternarVisibilidad() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (viewModel.contenidoVisible) "Ocultar lista" else "Mostrar lista")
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
                enter = fadeIn(animationSpec = tween(durationMillis = 500)),
                exit = fadeOut(animationSpec = tween(durationMillis = 400))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.elementosActuales.forEach { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🍕")
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = item)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = cerrarSesion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio de sesión")
            }
        }
    }
}

private val previewPizzeriaViewModel = PizzeriaViewModel()

@Preview(showBackground = true)
@Composable
fun MenuPizzeriaScreenPreview() {
    MenuPizzeriaScreen(viewModel = previewPizzeriaViewModel)
}