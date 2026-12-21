package com.pizzeria.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.pizzeria.app.R
import com.pizzeria.app.data.model.RolUsuario
import com.pizzeria.app.ui.auth.AuthViewModel
import com.pizzeria.app.ui.auth.LoginActivity
import com.pizzeria.app.ui.clientes.ClientesActivity
import com.pizzeria.app.ui.notificaciones.NotificacionesActivity
import com.pizzeria.app.ui.pedidos.PedidosActivity

class DashboardActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var tvBienvenida:       TextView
    private lateinit var tvRol:              TextView
    private lateinit var btnPedidos:         Button
    private lateinit var btnClientes:        Button
    private lateinit var btnNotificaciones:  Button
    private lateinit var btnCerrarSesion:    Button
    private lateinit var layoutAdmin:        View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        inicializarVistas()
        configurarUI()
        configurarListeners()

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        findViewById<View>(R.id.layoutDashboard).startAnimation(fadeIn)
    }

    private fun inicializarVistas() {
        tvBienvenida      = findViewById(R.id.tvBienvenida)
        tvRol             = findViewById(R.id.tvRolUsuario)
        btnPedidos        = findViewById(R.id.btnIrPedidos)
        btnClientes       = findViewById(R.id.btnIrClientes)
        btnNotificaciones = findViewById(R.id.btnIrNotificaciones)
        btnCerrarSesion   = findViewById(R.id.btnCerrarSesion)
        layoutAdmin       = findViewById(R.id.layoutAccionesAdmin)
    }

    private fun configurarUI() {
        val usuario = AuthViewModel.usuarioActual
        if (usuario == null) {
            irALogin()
            return
        }

        tvBienvenida.text = "¡Hola, ${usuario.nombre}! 🍕"
        tvRol.text        = "Rol: ${usuario.rol.name}"

        // Mostrar secciones según el rol
        when (usuario.rol) {
            RolUsuario.ADMIN -> {
                layoutAdmin.visibility = View.VISIBLE
                btnClientes.visibility = View.VISIBLE
            }
            RolUsuario.REPARTIDOR -> {
                layoutAdmin.visibility = View.VISIBLE
                btnClientes.visibility = View.GONE
            }
            RolUsuario.CLIENTE -> {
                layoutAdmin.visibility = View.GONE
                btnClientes.visibility = View.GONE
            }
        }
    }

    private fun configurarListeners() {
        btnPedidos.setOnClickListener {
            startActivity(Intent(this, PedidosActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        btnClientes.setOnClickListener {
            startActivity(Intent(this, ClientesActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        btnNotificaciones.setOnClickListener {
            startActivity(Intent(this, NotificacionesActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        btnCerrarSesion.setOnClickListener {
            authViewModel.cerrarSesion()
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            irALogin()
        }
    }

    private fun irALogin() {
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
}
