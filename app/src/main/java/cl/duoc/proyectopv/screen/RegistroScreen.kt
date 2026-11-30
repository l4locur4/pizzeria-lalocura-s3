// Paquete "screen": aquí van las pantallas (lo que el usuario ve)
package cl.duoc.proyectopv.screen

// Arrangement: cómo se reparte el espacio entre los elementos
import androidx.compose.foundation.layout.Arrangement
// Column: pone los elementos uno debajo del otro
import androidx.compose.foundation.layout.Column
// fillMaxSize / fillMaxWidth: ocupar toda la pantalla / todo el ancho
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
// padding: margen interior
import androidx.compose.foundation.layout.padding
// rememberScrollState + verticalScroll: permiten deslizar si los campos no caben
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
// Componentes de Material 3: botón, campo de texto y texto
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
// TextButton: botón de solo texto, para volver al inicio de sesión
import androidx.compose.material3.TextButton
// @Composable marca una función que dibuja interfaz
import androidx.compose.runtime.Composable
// Herramientas para guardar lo que el usuario escribe
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
// Modifier: cambia tamaño, margen, etc. de un componente
import androidx.compose.ui.Modifier
// Muestra puntitos en vez de la clave
import androidx.compose.ui.text.input.PasswordVisualTransformation
// dp: medida para tamaños; sp: medida para letras
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// @Preview permite ver la pantalla en Android Studio sin ejecutar la app
import androidx.compose.ui.tooling.preview.Preview
// El modelo Usuario (los 6 datos) y el ViewModel
import cl.duoc.proyectopv.model.Usuario
import cl.duoc.proyectopv.viewmodel.UsuarioViewModel

// PANTALLA 2: registro (pide los 6 datos del modelo Usuario)
@Composable
fun RegistroScreen(
    viewModel: UsuarioViewModel, // recibe el ViewModel para registrar
    volver: () -> Unit           // función que regresa a la pantalla anterior
) { // ahora la pantalla recibe 2 parámetros
    // Un estado por cada dato del modelo; guardan lo que el usuario escribe
    var nombre by remember { mutableStateOf("") }   // 1. nombre
    var apellido by remember { mutableStateOf("") } // 2. apellido
    var rut by remember { mutableStateOf("") }      // 3. RUT
    var correo by remember { mutableStateOf("") }   // 4. correo
    var telefono by remember { mutableStateOf("") } // 5. teléfono
    var clave by remember { mutableStateOf("") }    // 6. clave

    // Columna a pantalla completa, con margen y que se puede deslizar hacia abajo
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp) // 10 dp entre cada elemento
    ) {
        // Título de la pantalla
        Text("Registro", fontSize = 26.sp)

        // Un campo por dato: (valor actual, qué hacer al escribir, etiqueta, ancho completo)
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(apellido, { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(rut, { rut = it }, label = { Text("RUT") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
        // El campo clave oculta lo que se escribe
        OutlinedTextField(clave, { clave = it }, label = { Text("Clave") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())

        // Botón registrar
        Button(
            onClick = {
                // Armamos un Usuario con los 6 datos escritos
                val nuevo = Usuario(nombre, apellido, rut, correo, telefono, clave)
                // Se lo pasamos al ViewModel, que valida y lo guarda
                viewModel.registrar(nuevo)
            }, // fin de onClick
            modifier = Modifier.fillMaxWidth() // botón de ancho completo
        ) { Text("Registrarme") } // texto del botón

        // Muestra el mensaje del ViewModel (éxito o error)
        Text(viewModel.mensaje)

        // botón para regresar al inicio de sesión
        TextButton(onClick = volver) { Text("Volver al inicio de sesión") }
    } // fin de la columna
} // fin de RegistroScreen

// Vista previa: se ve en el panel Design de Android Studio
@Preview(showBackground = true) // showBackground pone fondo blanco
@Composable
fun RegistroScreenPreview() {
    RegistroScreen(UsuarioViewModel(), {}) // {} = función vacía: en la vista previa no se navega
} // fin de la vista previa
