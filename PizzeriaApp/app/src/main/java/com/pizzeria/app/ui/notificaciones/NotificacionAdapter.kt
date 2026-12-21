package com.pizzeria.app.ui.notificaciones

import android.graphics.Typeface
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
import com.pizzeria.app.data.model.Notificacion
import com.pizzeria.app.data.model.TipoNotificacion
import java.text.SimpleDateFormat
import java.util.Locale

class NotificacionAdapter(
    private val onLeerClick: (String) -> Unit
) : ListAdapter<Notificacion, NotificacionAdapter.NotifViewHolder>(NotifDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notificacion, parent, false)
        return NotifViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotifViewHolder, position: Int) {
        holder.bind(getItem(position))
        val fadeIn = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.fade_in)
        holder.itemView.startAnimation(fadeIn)
    }

    inner class NotifViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitulo:  TextView = itemView.findViewById(R.id.tvTituloNotif)
        private val tvMensaje: TextView = itemView.findViewById(R.id.tvMensajeNotif)
        private val tvFecha:   TextView = itemView.findViewById(R.id.tvFechaNotif)
        private val tvTipo:    TextView = itemView.findViewById(R.id.tvTipoNotif)
        private val btnLeer:   Button   = itemView.findViewById(R.id.btnMarcarLeida)

        private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL"))

        fun bind(notif: Notificacion) {
            tvTitulo.text  = notif.titulo
            tvMensaje.text = notif.mensaje
            tvFecha.text   = formatoFecha.format(notif.fecha)

            tvTipo.text = when (notif.tipo) {
                TipoNotificacion.PROMOCION -> "🎉 PROMOCIÓN"
                TipoNotificacion.ALERTA    -> "⚠️ ALERTA"
                TipoNotificacion.INFO      -> "ℹ️ INFO"
            }

            // No leídas en negrita con fondo destacado
            if (!notif.leida) {
                tvTitulo.setTypeface(null, Typeface.BOLD)
                itemView.setBackgroundResource(R.drawable.bg_notif_no_leida)
                btnLeer.visibility = View.VISIBLE
            } else {
                tvTitulo.setTypeface(null, Typeface.NORMAL)
                itemView.setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
                btnLeer.visibility = View.GONE
            }

            btnLeer.setOnClickListener { onLeerClick(notif.id) }
        }
    }

    class NotifDiffCallback : DiffUtil.ItemCallback<Notificacion>() {
        override fun areItemsTheSame(old: Notificacion, new: Notificacion) = old.id == new.id
        override fun areContentsTheSame(old: Notificacion, new: Notificacion) = old.leida == new.leida
    }
}
