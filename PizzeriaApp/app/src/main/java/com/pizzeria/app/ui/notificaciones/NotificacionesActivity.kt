package com.pizzeria.app.ui.notificaciones

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pizzeria.app.R

class NotificacionesActivity : AppCompatActivity() {

    private val viewModel: NotificacionViewModel by viewModels()

    private lateinit var recyclerNotif: RecyclerView
    private lateinit var btnMarcarTodas: Button
    private lateinit var tvSinNotif: TextView

    private lateinit var adapter: NotificacionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificaciones)

        recyclerNotif   = findViewById(R.id.recyclerNotificaciones)
        btnMarcarTodas  = findViewById(R.id.btnMarcarTodasLeidas)
        tvSinNotif      = findViewById(R.id.tvSinNotificaciones)

        adapter = NotificacionAdapter { id -> viewModel.marcarLeida(id) }
        recyclerNotif.layoutManager = LinearLayoutManager(this)
        recyclerNotif.adapter = adapter

        viewModel.notificaciones.observe(this) { lista ->
            adapter.submitList(lista)
            tvSinNotif.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        btnMarcarTodas.setOnClickListener { viewModel.marcarTodasLeidas() }

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Notificaciones"
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerNotif.startAnimation(fadeIn)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }
}
