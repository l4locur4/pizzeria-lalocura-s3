package cl.duoc.proyectopv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.util.Log

class RedBroadcastReceiver(
    private val onEstadoRedCambio: (String) -> Unit = {}
) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val sinConexion = intent?.getBooleanExtra(
            ConnectivityManager.EXTRA_NO_CONNECTIVITY,
            false
        ) ?: false

        val mensaje = if (sinConexion) {
            "Sin conexión de red en Pizzería La Locura"
        } else {
            "Conexión de red activa en Pizzería La Locura"
        }

        Log.d("RedReceiver", mensaje)
        onEstadoRedCambio(mensaje)
    }
}