package com.pizzeria.app.ui.clientes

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
import com.pizzeria.app.data.model.Cliente

class ClienteAdapter(
    private val onEditarClick:   (Cliente) -> Unit,
    private val onEliminarClick: (Cliente) -> Unit
) : ListAdapter<Cliente, ClienteAdapter.ClienteViewHolder>(ClienteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        holder.bind(getItem(position))
        val fadeIn = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.fade_in)
        holder.itemView.startAnimation(fadeIn)
    }

    inner class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre:       TextView = itemView.findViewById(R.id.tvNombreCliente)
        private val tvTelefono:     TextView = itemView.findViewById(R.id.tvTelefonoCliente)
        private val tvDireccion:    TextView = itemView.findViewById(R.id.tvDireccionCliente)
        private val tvEmail:        TextView = itemView.findViewById(R.id.tvEmailCliente)
        private val tvPreferencias: TextView = itemView.findViewById(R.id.tvPreferenciasCliente)
        private val btnEditar:      Button   = itemView.findViewById(R.id.btnEditarCliente)
        private val btnEliminar:    Button   = itemView.findViewById(R.id.btnEliminarCliente)

        fun bind(cliente: Cliente) {
            tvNombre.text       = cliente.nombre
            tvTelefono.text     = "📞 ${cliente.telefono}"
            tvDireccion.text    = "📍 ${cliente.direccion}"
            tvEmail.text        = "✉️ ${cliente.email}"
            tvPreferencias.text = if (cliente.preferencias.isNotBlank())
                "Preferencias: ${cliente.preferencias}" else ""
            tvPreferencias.visibility = if (cliente.preferencias.isNotBlank()) View.VISIBLE else View.GONE

            btnEditar.setOnClickListener   { onEditarClick(cliente) }
            btnEliminar.setOnClickListener { onEliminarClick(cliente) }
        }
    }

    class ClienteDiffCallback : DiffUtil.ItemCallback<Cliente>() {
        override fun areItemsTheSame(old: Cliente, new: Cliente) = old.id == new.id
        override fun areContentsTheSame(old: Cliente, new: Cliente) = old == new
    }
}
