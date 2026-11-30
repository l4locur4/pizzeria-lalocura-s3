package cl.duoc.proyectopv.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.proyectopv.data.UsuarioRepositorio
import cl.duoc.proyectopv.model.Usuario
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class UsuarioViewModel : ViewModel() {

    var mensaje by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    var usuarioLogueado by mutableStateOf<String?>(null)
        private set

    fun limpiarMensaje() {
        mensaje = ""
        usuarioLogueado = null
    }

    fun registrar(usuario: Usuario) {
        if (usuario.nombre.isBlank() || usuario.apellido.isBlank() || usuario.rut.isBlank() ||
            usuario.correo.isBlank() || usuario.telefono.isBlank() || usuario.clave.isBlank()
        ) {
            mensaje = "Completa los 6 campos"
            return
        }
        if (UsuarioRepositorio.buscarPorCorreo(usuario.correo) != null) {
            mensaje = "Ese correo ya está registrado"
            return
        }
        UsuarioRepositorio.agregar(usuario)
        mensaje = "Registro exitoso"
    }

    fun iniciarSesion(correo: String, clave: String) {
        viewModelScope.launch {
            cargando = true
            mensaje = ""
            usuarioLogueado = null
            delay(2000)
            val usuario = UsuarioRepositorio.buscarPorCorreo(correo)
            if (usuario != null && usuario.clave == clave) {
                usuarioLogueado = usuario.nombre
                mensaje = "Bienvenido/a, ${usuario.nombre}"
            } else {
                usuarioLogueado = null
                mensaje = "Correo o clave incorrectos"
            }
            cargando = false
        }
    }

    fun recuperarClave(correo: String, nuevaClave: String) {
        mensaje = when {
            UsuarioRepositorio.buscarPorCorreo(correo) == null -> "Ese correo no está registrado"
            nuevaClave.isBlank() -> "Escribe una clave nueva"
            else -> {
                UsuarioRepositorio.cambiarClave(correo, nuevaClave)
                "Clave actualizada"
            }
        }
    }
}