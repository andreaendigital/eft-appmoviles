package com.pizzeria.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

/**
 * BroadcastReceiver que recibe actualizaciones de estado de pedidos
 * enviadas por PedidoService.
 *
 * Registrado dinámicamente en PedidosActivity (no en Manifest)
 * para que solo reaccione cuando la pantalla está visible.
 */
class PedidoReceiver : BroadcastReceiver() {

    // Callback hacia la Activity; se asigna al registrar el receiver
    var onPedidoActualizado: ((pedidoId: String, estado: String) -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PEDIDO_ACTUALIZADO) return

        val pedidoId = intent.getStringExtra(EXTRA_PEDIDO_ID) ?: return
        val estado   = intent.getStringExtra(EXTRA_ESTADO)    ?: return

        Log.d(TAG, "Broadcast recibido — Pedido $pedidoId → $estado")

        // Notifica a la Activity para que refresque la lista
        onPedidoActualizado?.invoke(pedidoId, estado)
            ?: Toast.makeText(context, "Pedido $pedidoId actualizado: $estado", Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val TAG                      = "PedidoReceiver"
        const val ACTION_PEDIDO_ACTUALIZADO = "com.pizzeria.app.PEDIDO_ACTUALIZADO"
        const val EXTRA_PEDIDO_ID          = "extra_pedido_id"
        const val EXTRA_ESTADO             = "extra_estado"
    }
}
