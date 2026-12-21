package com.pizzeria.app.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.pizzeria.app.PizzeriaApplication
import com.pizzeria.app.R
import com.pizzeria.app.data.model.EstadoPedido
import com.pizzeria.app.data.repository.PedidoRepository
import com.pizzeria.app.receiver.PedidoReceiver
import com.pizzeria.app.ui.pedidos.PedidosActivity

/**
 * Servicio en segundo plano que revisa cada 30 segundos si hay
 * pedidos EN_CAMINO y emite una notificación real del sistema.
 *
 * Ciclo de vida:
 *   startService() → onStartCommand() → handler ejecuta cada 30 s
 *   stopService()  → onDestroy()       → handler cancelado
 */
class PedidoService : Service() {

    private val repository = PedidoRepository()
    private val handler     = Handler(Looper.getMainLooper())
    private var notifId     = 1000

    // Runnable que se re-encola a sí mismo cada 30 segundos
    private val verificador = object : Runnable {
        override fun run() {
            verificarPedidosActivos()
            handler.postDelayed(this, INTERVALO_MS)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Servicio iniciado")
        handler.post(verificador)                 // primera ejecución inmediata
        return START_STICKY                        // el sistema lo reinicia si lo mata
    }

    override fun onBind(intent: Intent?): IBinder? = null  // no es bound service

    override fun onDestroy() {
        handler.removeCallbacks(verificador)
        Log.d(TAG, "Servicio detenido")
        super.onDestroy()
    }

    // ── Lógica principal ────────────────────────────────────────────────────

    private fun verificarPedidosActivos() {
        try {
            val enCamino = repository.obtenerPorEstado(EstadoPedido.EN_CAMINO)

            enCamino.forEach { pedido ->
                // Notificación real del sistema
                emitirNotificacion(
                    id      = notifId++,
                    titulo  = "🏍 Pedido en camino",
                    mensaje = "El pedido de ${pedido.clienteNombre} está en camino. Total: $${pedido.total.toLong()}"
                )

                // Broadcast para que el Receiver actualice la UI si está visible
                val broadcast = Intent(PedidoReceiver.ACTION_PEDIDO_ACTUALIZADO).apply {
                    putExtra(PedidoReceiver.EXTRA_PEDIDO_ID, pedido.id)
                    putExtra(PedidoReceiver.EXTRA_ESTADO,    pedido.estado.name)
                    setPackage(packageName)
                }
                sendBroadcast(broadcast)
            }

            Log.d(TAG, "Verificación: ${enCamino.size} pedido(s) en camino")
        } catch (e: Exception) {
            Log.e(TAG, "Error en verificación: ${e.message}")
        }
    }

    private fun emitirNotificacion(id: Int, titulo: String, mensaje: String) {
        // Intent que abre PedidosActivity al tocar la notificación
        val abrirPedidos = Intent(this, PedidosActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, id, abrirPedidos,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(this, PizzeriaApplication.CANAL_PEDIDOS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(id, notif)
    }

    companion object {
        private const val TAG          = "PedidoService"
        const val INTERVALO_MS         = 30_000L   // 30 segundos
    }
}
