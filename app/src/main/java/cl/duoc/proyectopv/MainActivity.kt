// Paquete principal de la app
package cl.duoc.proyectopv

// Bundle: datos que Android le pasa a la pantalla al crearla
import android.os.Bundle
// ComponentActivity: la "ventana" base de una app con Compose
import androidx.activity.ComponentActivity
// setContent: indica qué dibujar con Compose
import androidx.activity.compose.setContent
// enableEdgeToEdge: la app usa toda la pantalla, incluso detrás de la barra de estado
import androidx.activity.enableEdgeToEdge
// MaterialTheme: colores y letras por defecto de Material 3
import androidx.compose.material3.MaterialTheme
// ahora se importa Navegacion en vez de LoginScreen, Scaffold, Box y el ViewModel
import cl.duoc.proyectopv.screen.Navegacion

// Punto de entrada: ahora muestra la navegación con las 3 pantallas
class MainActivity : ComponentActivity() {
    // onCreate se ejecuta cuando se abre la app
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // primero lo que hace Android por defecto
        enableEdgeToEdge() // usar toda la pantalla
        setContent { // desde aquí dibujamos con Compose
            MaterialTheme { // aplicamos el tema de Material 3
                Navegacion() // la navegación decide qué pantalla mostrar (Scaffold y ViewModel pasaron a Navegacion.kt)
            } // fin del tema
        } // fin de setContent
    } // fin de onCreate
} // fin de MainActivity
