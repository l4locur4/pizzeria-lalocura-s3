package cl.duoc.proyectopv

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class PedidoNotificacionService : Service() {

    companion object {
        const val CHANNEL_ID = "pedidos_la_locura_canal"
        const val EXTRA_TITULO = "EXTRA_TITULO"
        const val EXTRA_ESTADO_PEDIDO = "EXTRA_ESTADO_PEDIDO"
        const val EXTRA_PEDIDO_ID = "EXTRA_PEDIDO_ID"

        fun lanzarNotificacion(
            context: Context,
            pedidoId: Int,
            titulo: String,
            estadoPedido: String
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permiso = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                )
                if (permiso != PackageManager.PERMISSION_GRANTED) {
                    Log.w("PedidoService", "Permiso POST_NOTIFICATIONS no concedido")
                    return
                }
            }

            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                putExtra(EXTRA_PEDIDO_ID, pedidoId)
                putExtra(EXTRA_TITULO, titulo)
                putExtra(EXTRA_ESTADO_PEDIDO, estadoPedido)
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalNotificacion()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pedidoId = intent?.getIntExtra(EXTRA_PEDIDO_ID, 0) ?: 0
        val titulo = intent?.getStringExtra(EXTRA_TITULO) ?: "Pizzería La Locura"
        val estadoPedido = intent?.getStringExtra(EXTRA_ESTADO_PEDIDO) ?: "En preparación"

        val mensajeAlerta = when (estadoPedido) {
            "En camino" -> "Pedido #$pedidoId va en camino. Prepárate para recibirlo."
            "Entregado" -> "Pedido #$pedidoId entregado. ¡Gracias por tu preferencia!"
            else -> "Pedido #$pedidoId actualizado: $estadoPedido"
        }

        mostrarNotificacion(pedidoId, titulo, mensajeAlerta)
        Log.d("PedidoService", "Notificación emitida: $mensajeAlerta")

        stopSelf(startId)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Alertas de Pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones automáticas de estado y entrega de pedidos"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    private fun mostrarNotificacion(pedidoId: Int, titulo: String, texto: String) {
        val intentAbrirApp = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            pedidoId,
            intentAbrirApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(
                if (pedidoId > 0) pedidoId else 1001,
                notificacion
            )
        } catch (ex: SecurityException) {
            Log.e("PedidoService", "Error de permiso al mostrar notificación", ex)
        }
    }
}
