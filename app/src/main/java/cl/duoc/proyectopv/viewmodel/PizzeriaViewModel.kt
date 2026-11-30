package cl.duoc.proyectopv.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.proyectopv.data.PizzeriaRepositorio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PizzeriaViewModel(
    private val repositorio: PizzeriaRepositorio = PizzeriaRepositorio()
) : ViewModel() {

    var seccionActual by mutableStateOf("Pedidos")
        private set

    var elementosActuales by mutableStateOf(repositorio.obtenerPedidos())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var contenidoVisible by mutableStateOf(true)
        private set

    var mensajeEstado by mutableStateOf("Resumen de pedidos al día")
        private set

    init {
        cargarSeccion("Pedidos", "Cargando pedidos...")
    }

    fun cargarSeccion(
        nuevaSeccion: String,
        mensajeCarga: String = "Cargando datos..."
    ) {
        viewModelScope.launch {
            contenidoVisible = false
            isLoading = true
            mensajeEstado = mensajeCarga

            delay(900)

            seccionActual = nuevaSeccion
            elementosActuales = when (nuevaSeccion) {
                "Clientes" -> repositorio.obtenerClientes()
                "Productos" -> repositorio.obtenerProductos()
                else -> repositorio.obtenerPedidos()
            }
            mensajeEstado = "Mostrando ${nuevaSeccion.lowercase()} de Pizzería La Locura"
            isLoading = false
            delay(80)
            contenidoVisible = true
        }
    }

    fun generarResumen() {
        cargarSeccion(
            nuevaSeccion = seccionActual,
            mensajeCarga = "Generando resumen de ${seccionActual.lowercase()}..."
        )
    }

    fun alternarVisibilidad() {
        contenidoVisible = !contenidoVisible
    }
}