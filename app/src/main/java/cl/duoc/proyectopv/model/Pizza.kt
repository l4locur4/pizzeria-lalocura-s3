package cl.duoc.proyectopv.model

data class Pizza(
    val nombre: String,
    val precio: Int,
    val ingredientes: String,
    val tamano: String
)

data class Pedido(
    val id: Int,
    val correoUsuario: String,
    val nombreUsuario: String,
    val pizza: Pizza,
    val preferenciasEntrega: String,
    val estado: String = "En preparación" // "En preparación", "En camino", "Entregado"
)
