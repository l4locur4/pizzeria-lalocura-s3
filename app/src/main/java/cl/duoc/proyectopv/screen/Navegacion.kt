package cl.duoc.proyectopv.screen

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.proyectopv.viewmodel.PizzeriaViewModel
import cl.duoc.proyectopv.viewmodel.UsuarioViewModel

@Composable
fun Navegacion() {
    val navController = rememberNavController()
    val viewModel: UsuarioViewModel = viewModel()
    val pizzeriaViewModel: PizzeriaViewModel = viewModel()

    fun ir(ruta: String) {
        viewModel.limpiarMensaje()
        navController.navigate(ruta)
    }

    fun volver() {
        viewModel.limpiarMensaje()
        navController.popBackStack()
    }

    Scaffold { padding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(animationSpec = tween(500)) },
            exitTransition = { fadeOut(animationSpec = tween(500)) },
            popEnterTransition = { fadeIn(animationSpec = tween(500)) },
            popExitTransition = { fadeOut(animationSpec = tween(500)) }
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    irARegistro = { ir("registro") },
                    irARecuperar = { ir("recuperar") },
                    irAMenu = { ir("menu_pizzeria") }
                )
            }
            composable("registro") {
                RegistroScreen(viewModel = viewModel, volver = { volver() })
            }
            composable("recuperar") {
                RecuperarScreen(viewModel = viewModel, volver = { volver() })
            }
            composable("menu_pizzeria") {
                MenuPizzeriaScreen(
                    viewModel = pizzeriaViewModel,
                    cerrarSesion = {
                        navController.popBackStack("login", inclusive = false)
                    }
                )
            }
        }
    }
}