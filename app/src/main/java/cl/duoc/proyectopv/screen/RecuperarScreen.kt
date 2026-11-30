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
// El ViewModel que hace la lógica de esta pantalla
import cl.duoc.proyectopv.viewmodel.UsuarioViewModel

// PANTALLA 3: recuperar clave (con el correo se asigna una clave nueva)
@Composable
fun RecuperarScreen(
    viewModel: UsuarioViewModel, // recibe el ViewModel para cambiar la clave
    volver: () -> Unit           // función que regresa a la pantalla anterior
) { // ahora la pantalla recibe 2 parámetros
    // Lo que el usuario escribe en cada campo
    var correo by remember { mutableStateOf("") }     // correo registrado
    var nuevaClave by remember { mutableStateOf("") } // clave nueva

    // Columna a pantalla completa con margen de 24 dp
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp) // 12 dp entre cada elemento
    ) {
        // Título de la pantalla
        Text("Recuperar clave", fontSize = 26.sp)

        // Campo del correo con el que se registró
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo registrado") },
            modifier = Modifier.fillMaxWidth())
        // Campo de la clave nueva (oculta lo que se escribe)
        OutlinedTextField(nuevaClave, { nuevaClave = it }, label = { Text("Clave nueva") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())

        // Botón: le pide al ViewModel que cambie la clave
        Button(onClick = { viewModel.recuperarClave(correo, nuevaClave) },
            modifier = Modifier.fillMaxWidth()) { Text("Cambiar clave") }

        // Muestra el mensaje del ViewModel (éxito o error)
        Text(viewModel.mensaje)

        // botón para regresar al inicio de sesión
        TextButton(onClick = volver) { Text("Volver al inicio de sesión") }
    } // fin de la columna
} // fin de RecuperarScreen

// Vista previa: se ve en el panel Design de Android Studio
@Preview(showBackground = true) // showBackground pone fondo blanco
@Composable
fun RecuperarScreenPreview() {
    RecuperarScreen(UsuarioViewModel(), {}) // {} = función vacía: en la vista previa no se navega
} // fin de la vista previa
