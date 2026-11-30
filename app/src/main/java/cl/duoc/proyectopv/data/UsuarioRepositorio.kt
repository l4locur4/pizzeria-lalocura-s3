// Paquete "data": aquí se guardan y buscan los datos
package cl.duoc.proyectopv.data

// Importamos el modelo Usuario para poder usarlo en este archivo
import cl.duoc.proyectopv.model.Usuario

// DATOS: "object" significa que existe UNA sola copia del repositorio en toda la app.
// Los usuarios se guardan en una lista en memoria (se borran al cerrar la app).
object UsuarioRepositorio {

    // Lista privada (solo este archivo la toca) y mutable (se puede agregar y cambiar)
    private val usuarios = mutableListOf(
        // Usuario de prueba para poder iniciar sesión sin registrarse antes
        Usuario("Ana", "Pérez", "11.111.111-1", "ana@duoc.cl", "912345678", "1234")
    ) // fin de la lista

    // Agrega un usuario nuevo al final de la lista
    fun agregar(usuario: Usuario) {
        usuarios.add(usuario) // add() mete el usuario en la lista
    } // fin de agregar

    // Busca un usuario por su correo; devuelve el usuario o null si no existe ("Usuario?")
    fun buscarPorCorreo(correo: String): Usuario? =
        // find recorre la lista y devuelve el primero que cumple la condición
        // ignoreCase = true: da lo mismo si el correo viene en mayúsculas o minúsculas
        usuarios.find { it.correo.equals(correo, ignoreCase = true) }

    // Cambia la clave del usuario que tenga ese correo
    fun cambiarClave(correo: String, nuevaClave: String) {
        // Buscamos el usuario; si no existe (null), "?: return" sale de la función
        val usuario = buscarPorCorreo(correo) ?: return
        // Averiguamos en qué posición de la lista está
        val posicion = usuarios.indexOf(usuario)
        // Lo reemplazamos por una copia igual pero con la clave nueva
        usuarios[posicion] = usuario.copy(clave = nuevaClave)
    } // fin de cambiarClave
} // fin del repositorio
