package cl.duoc.proyectopv.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.proyectopv.R
import cl.duoc.proyectopv.viewmodel.UsuarioViewModel

@Composable
fun LoginScreen(
    viewModel: UsuarioViewModel,
    irARegistro: () -> Unit,
    irARecuperar: () -> Unit,
    irAMenu: () -> Unit = {}
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    LaunchedEffect(viewModel.usuarioLogueado) {
        if (viewModel.usuarioLogueado != null) {
            irAMenu()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_pizzeria),
            contentDescription = "Logo de Pizzería La Locura",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .align(Alignment.CenterHorizontally)
        )

        Text("Iniciar sesión", fontSize = 26.sp)

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Clave") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.iniciarSesion(correo, clave) },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar")
        }

        if (viewModel.cargando) {
            CircularProgressIndicator()
        } else {
            Text(viewModel.mensaje)
        }

        TextButton(onClick = irARegistro) { Text("¿No tienes cuenta? Regístrate") }
        TextButton(onClick = irARecuperar) { Text("¿Olvidaste tu clave?") }
    }
}

private val previewUsuarioViewModel = UsuarioViewModel()

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(previewUsuarioViewModel, {}, {}, {})
}