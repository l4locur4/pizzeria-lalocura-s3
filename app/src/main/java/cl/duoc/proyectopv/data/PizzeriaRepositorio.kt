package cl.duoc.proyectopv.data

import cl.duoc.proyectopv.model.Pedido
import cl.duoc.proyectopv.model.Pizza

object PizzeriaRepositorio {

    private var siguienteIdPedido = 104

    private val catalogoPizzas = listOf(
        Pizza("La Locura Familiar", 14990, "Pepperoni, tocino, extra queso", "Familiar"),
        Pizza("Napolitana Clásica", 11990, "Tomate, mozzarella, albahaca", "Mediana"),
        Pizza("Mechada BBQ", 15490, "Carne mechada, cebolla morada, BBQ", "Familiar"),
        Pizza("Combo Bebida + Palitos", 4500, "Bebida 1.5L + Palitos de ajo", "Único")
    )

    private val pedidos = mutableListOf(
        Pedido(101, "ana@duoc.cl", "Ana Pérez", catalogoPizzas[0], "Mesa 4", "En preparación"),
        Pedido(102, "ana@duoc.cl", "Ana Pérez", catalogoPizzas[1], "Retiro en local", "En camino"),
        Pedido(103, "ana@duoc.cl", "Ana Pérez", catalogoPizzas[2], "Delivery Quillota centro", "Entregado")
    )

    private val historialEventos = mutableListOf(
        "Sistema iniciado con 3 pedidos base"
    )

    fun obtenerProductos(): List<Pizza> = catalogoPizzas

    fun obtenerPedidos(): List<Pedido> = pedidos.toList()

    fun agregarPedido(
        correoUsuario: String,
        pizza: Pizza,
        preferenciasEntrega: String,
        estado: String = "En preparación"
    ): Result<Pedido> {
        val usuario = UsuarioRepositorio.buscarPorCorreo(correoUsuario)
            ?: return Result.failure(NoSuchElementException("Usuario no registrado: $correoUsuario"))
        if (pizza.nombre.isBlank() || pizza.tamano.isBlank()) {
            return Result.failure(IllegalArgumentException("Nombre y tamaño de pizza son obligatorios"))
        }
        val nuevo = Pedido(
            id = siguienteIdPedido++,
            correoUsuario = usuario.correo,
            nombreUsuario = usuario.nombre,
            pizza = pizza,
            preferenciasEntrega = preferenciasEntrega.trim(),
            estado = estado.trim()
        )
        pedidos.add(0, nuevo)
        registrarEvento("Pedido #${nuevo.id} creado para ${usuario.correo} (${nuevo.estado})")
        return Result.success(nuevo)
    }

    fun actualizarEstadoPedido(id: Int, nuevoEstado: String): Result<Pedido> {
        val idx = pedidos.indexOfFirst { it.id == id }
        if (idx == -1) {
            return Result.failure(NoSuchElementException("Pedido #$id no encontrado"))
        }
        val actualizado = pedidos[idx].copy(estado = nuevoEstado)
        pedidos[idx] = actualizado
        registrarEvento("Pedido #$id cambió a '$nuevoEstado'")
        return Result.success(actualizado)
    }

    fun eliminarPedido(id: Int): Result<Unit> {
        val eliminado = pedidos.removeIf { it.id == id }
        if (!eliminado) {
            return Result.failure(NoSuchElementException("Pedido #$id no encontrado"))
        }
        registrarEvento("Pedido #$id eliminado")
        return Result.success(Unit)
    }

    fun filtrarPedidos(texto: String, estado: String = "Todos"): List<Pedido> {
        val consulta = texto.trim()
        return pedidos.filter { pedido ->
            val coincideEstado = estado.equals("Todos", ignoreCase = true) ||
                    pedido.estado.equals(estado, ignoreCase = true)
            val coincideTexto = consulta.isEmpty() ||
                    pedido.id.toString().contains(consulta) ||
                    pedido.nombreUsuario.contains(consulta, ignoreCase = true) ||
                    pedido.correoUsuario.contains(consulta, ignoreCase = true) ||
                    pedido.pizza.nombre.contains(consulta, ignoreCase = true) ||
                    pedido.pizza.ingredientes.contains(consulta, ignoreCase = true) ||
                    pedido.estado.contains(consulta, ignoreCase = true)
            coincideEstado && coincideTexto
        }
    }

    fun obtenerHistorial(): List<String> = historialEventos.toList()

    private fun registrarEvento(detalle: String) {
        historialEventos.add(0, detalle)
    }
}
