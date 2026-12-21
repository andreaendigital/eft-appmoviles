package com.pizzeria.app.ui.pedidos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pizzeria.app.R
import com.pizzeria.app.data.model.EstadoPedido
import com.pizzeria.app.data.model.Pedido
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class PedidoAdapter(
    private val onEstadoClick:   (Pedido) -> Unit,
    private val onEliminarClick: (Pedido) -> Unit,
    private val onAsignarClick:  (Pedido) -> Unit
) : ListAdapter<Pedido, PedidoAdapter.PedidoViewHolder>(PedidoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        holder.bind(getItem(position))
        // Animación fade-in en cada ítem
        val fadeIn = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.fade_in)
        holder.itemView.startAnimation(fadeIn)
    }

    inner class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPedidoId:      TextView = itemView.findViewById(R.id.tvPedidoId)
        private val tvCliente:       TextView = itemView.findViewById(R.id.tvClientePedido)
        private val tvEstado:        TextView = itemView.findViewById(R.id.tvEstadoPedido)
        private val tvTotal:         TextView = itemView.findViewById(R.id.tvTotalPedido)
        private val tvFecha:         TextView = itemView.findViewById(R.id.tvFechaPedido)
        private val tvPizzas:        TextView = itemView.findViewById(R.id.tvPizzasPedido)
        private val btnCambiarEstado: Button  = itemView.findViewById(R.id.btnCambiarEstado)
        private val btnAsignar:       Button  = itemView.findViewById(R.id.btnAsignarRepartidor)
        private val btnEliminar:      Button  = itemView.findViewById(R.id.btnEliminarPedido)

        private val formatoMoneda  = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        private val formatoFecha   = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL"))

        fun bind(pedido: Pedido) {
            tvPedidoId.text = "Pedido #${pedido.id}"
            tvCliente.text  = pedido.clienteNombre
            tvEstado.text   = pedido.estado.etiqueta
            tvTotal.text    = formatoMoneda.format(pedido.total)
            tvFecha.text    = formatoFecha.format(pedido.fechaCreacion)
            tvPizzas.text   = pedido.pizzas.joinToString(", ") { "${it.tipo} (${it.tamano.etiqueta})" }

            // Color según estado
            val colorEstado = when (pedido.estado) {
                EstadoPedido.EN_PREPARACION -> android.R.color.holo_orange_dark
                EstadoPedido.EN_CAMINO      -> android.R.color.holo_blue_dark
                EstadoPedido.ENTREGADO      -> android.R.color.holo_green_dark
                EstadoPedido.CANCELADO      -> android.R.color.holo_red_dark
            }
            tvEstado.setTextColor(itemView.context.getColor(colorEstado))

            // Solo mostrar "Asignar" si está en preparación y es delivery
            btnAsignar.visibility = if (
                pedido.estado == EstadoPedido.EN_PREPARACION &&
                pedido.tipoEntrega == com.pizzeria.app.data.model.TipoEntrega.DOMICILIO
            ) View.VISIBLE else View.GONE

            btnCambiarEstado.setOnClickListener { onEstadoClick(pedido) }
            btnAsignar.setOnClickListener       { onAsignarClick(pedido) }
            btnEliminar.setOnClickListener      { onEliminarClick(pedido) }
        }
    }

    class PedidoDiffCallback : DiffUtil.ItemCallback<Pedido>() {
        override fun areItemsTheSame(old: Pedido, new: Pedido) = old.id == new.id
        override fun areContentsTheSame(old: Pedido, new: Pedido) =
            old.estado == new.estado && old.repartidorId == new.repartidorId
    }
}
