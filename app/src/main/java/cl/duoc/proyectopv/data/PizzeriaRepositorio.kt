package cl.duoc.proyectopv.data

class PizzeriaRepositorio {

    fun obtenerClientes(): List<String> = listOf(
        "Camila Rojas - Mesa 4 (Clienta frecuente)",
        "Matías Soto - Delivery Quillota centro",
        "Valentina Pérez - Retiro en local",
        "Diego Muñoz - Pedido familiar viernes"
    )

    fun obtenerProductos(): List<String> = listOf(
        "Pizza La Locura Familiar - $14.990 (Pepperoni, tocino, extra queso)",
        "Pizza Napolitana Clásica - $11.990 (Tomate, mozzarella, albahaca)",
        "Pizza Mechada BBQ - $15.490 (Carne mechada, cebolla morada, BBQ)",
        "Bebida 1.5L + Palitos de ajo - $4.500"
    )

    fun obtenerPedidos(): List<String> = listOf(
        "Pedido #101 - 2x La Locura Familiar - En horno",
        "Pedido #102 - 1x Napolitana Clásica - Listo para retiro",
        "Pedido #103 - 1x Mechada BBQ + Combo - En reparto"
    )
}