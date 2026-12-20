package cl.duoc.proyectopv.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.proyectopv.data.PizzeriaRepositorio
import cl.duoc.proyectopv.data.UsuarioRepositorio
import cl.duoc.proyectopv.model.Pedido
import cl.duoc.proyectopv.model.Pizza
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PizzeriaViewModel : ViewModel() {

    var seccionActual by mutableStateOf("Pedidos")
        private set

    var elementosActuales by mutableStateOf<List<String>>(emptyList())
        private set

    var pedidosFiltrados by mutableStateOf<List<Pedido>>(PizzeriaRepositorio.obtenerPedidos())
        private set

    var historialEventos by mutableStateOf<List<String>>(PizzeriaRepositorio.obtenerHistorial())
        private set

    var textoBusqueda by mutableStateOf("")
        private set

    var filtroEstado by mutableStateOf("Todos")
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

            delay(400)

            seccionActual = nuevaSeccion
            actualizarListaVisible()
            mensajeEstado = "Mostrando ${nuevaSeccion.lowercase()} de Pizzería La Locura"
            isLoading = false
            delay(60)
            contenidoVisible = true
        }
    }

    fun actualizarBusqueda(nuevoTexto: String) {
        textoBusqueda = nuevoTexto
        aplicarFiltros()
    }

    fun actualizarFiltroEstado(nuevoEstado: String) {
        filtroEstado = nuevoEstado
        aplicarFiltros()
    }

    private fun aplicarFiltros() {
        pedidosFiltrados = PizzeriaRepositorio.filtrarPedidos(textoBusqueda, filtroEstado)
        if (seccionActual == "Pedidos") {
            elementosActuales = pedidosFiltrados.map { formatearPedido(it) }
        }
    }

    fun crearPedido(
        correoUsuario: String,
        pizza: Pizza,
        preferenciasEntrega: String
    ) {
        PizzeriaRepositorio.agregarPedido(correoUsuario, pizza, preferenciasEntrega)
            .onSuccess { nuevo ->
                mensajeEstado = "Pedido #${nuevo.id} creado correctamente"
                refrescarEstado()
            }
            .onFailure { error ->
                mensajeEstado = error.message ?: "No se pudo crear el pedido"
            }
    }

    fun cambiarEstadoPedido(id: Int, nuevoEstado: String) {
        PizzeriaRepositorio.actualizarEstadoPedido(id, nuevoEstado)
            .onSuccess { pedido ->
                mensajeEstado = "Pedido #${pedido.id} actualizado a $nuevoEstado"
                refrescarEstado()
            }
            .onFailure { error ->
                mensajeEstado = error.message ?: "No se pudo actualizar el pedido"
            }
    }

    fun eliminarPedido(id: Int) {
        PizzeriaRepositorio.eliminarPedido(id)
            .onSuccess {
                mensajeEstado = "Pedido #$id eliminado"
                refrescarEstado()
            }
            .onFailure { error ->
                mensajeEstado = error.message ?: "No se pudo eliminar el pedido"
            }
    }

    fun cargarPedidosDesdeProvider(pedidos: List<String>) {
        viewModelScope.launch {
            contenidoVisible = false
            isLoading = true
            mensajeEstado = "Leyendo pedidos desde ContentProvider..."

            delay(300)

            seccionActual = "Pedidos"
            elementosActuales = if (pedidos.isEmpty()) {
                listOf("No hay pedidos registrados en el ContentProvider")
            } else {
                pedidos
            }
            mensajeEstado = "Pedidos cargados desde ContentProvider (${pedidos.size})"
            isLoading = false
            delay(60)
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

    fun actualizarMensajeRed(nuevoMensaje: String) {
        mensajeEstado = nuevoMensaje
    }

    private fun refrescarEstado() {
        pedidosFiltrados = PizzeriaRepositorio.filtrarPedidos(textoBusqueda, filtroEstado)
        historialEventos = PizzeriaRepositorio.obtenerHistorial()
        actualizarListaVisible()
    }

    private fun actualizarListaVisible() {
        elementosActuales = when (seccionActual) {
            "Productos" -> PizzeriaRepositorio.obtenerProductos().map {
                "${it.nombre} - $${it.precio} (${it.ingredientes})"
            }
            "Historial" -> historialEventos
            else -> pedidosFiltrados.map { formatearPedido(it) }
        }
    }

    private fun formatearPedido(p: Pedido): String =
        "Pedido #${p.id} - ${p.pizza.nombre} (${p.nombreUsuario}) - ${p.estado}"
}
