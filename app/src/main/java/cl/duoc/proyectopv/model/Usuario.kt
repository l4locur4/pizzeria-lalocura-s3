// Paquete "model": aquí van las clases que describen los datos de la app
package cl.duoc.proyectopv.model

// MODELO: describe cómo es un usuario.
// "data class" crea automáticamente equals, toString y copy (copiar cambiando un dato).
data class Usuario(
    val nombre: String,     // 1. nombre del usuario (ej: "Ana")
    val apellido: String,   // 2. apellido del usuario (ej: "Pérez")
    val rut: String,        // 3. RUT del usuario (ej: "11.111.111-1")
    val correo: String,     // 4. correo; se usa para iniciar sesión y recuperar la clave
    val telefono: String,   // 5. teléfono de contacto (ej: "912345678")
    val clave: String       // 6. contraseña para entrar a la app
) // fin de la clase Usuario
