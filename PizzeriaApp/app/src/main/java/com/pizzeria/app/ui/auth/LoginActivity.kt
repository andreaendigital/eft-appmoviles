package com.pizzeria.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.pizzeria.app.R
import com.pizzeria.app.data.model.RolUsuario
import com.pizzeria.app.ui.dashboard.DashboardActivity

class LoginActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvOlvidePassword: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        inicializarVistas()
        aplicarAnimacionEntrada()
        configurarObservadores()
        configurarListeners()
    }

    private fun inicializarVistas() {
        etEmail        = findViewById(R.id.etEmail)
        etPassword     = findViewById(R.id.etPassword)
        btnLogin       = findViewById(R.id.btnLogin)
        tvOlvidePassword = findViewById(R.id.tvOlvidePassword)
        progressBar    = findViewById(R.id.progressBar)
    }

    private fun aplicarAnimacionEntrada() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        findViewById<View>(R.id.layoutContenido).startAnimation(fadeIn)
    }

    private fun configurarObservadores() {
        viewModel.resultadoLogin.observe(this) { resultado ->
            if (resultado.exito) {
                val usuario = resultado.datos!!
                val destino = when (usuario.rol) {
                    RolUsuario.ADMIN, RolUsuario.REPARTIDOR -> DashboardActivity::class.java
                    RolUsuario.CLIENTE                      -> DashboardActivity::class.java
                }
                startActivity(Intent(this, destino).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            } else {
                mostrarError(resultado.error ?: "Error desconocido")
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            btnLogin.isEnabled     = !cargando
        }
    }

    private fun configurarListeners() {
        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString()
            val password = etPassword.text.toString()

            when {
                email.isBlank()    -> etEmail.error    = "Ingresa tu email"
                password.isBlank() -> etPassword.error = "Ingresa tu contraseña"
                else               -> viewModel.iniciarSesion(email, password)
            }
        }

        tvOlvidePassword.setOnClickListener {
            startActivity(Intent(this, RecuperarPasswordActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        // Animación de sacudida en los campos
        val shake = AnimationUtils.loadAnimation(this, R.anim.shake)
        etEmail.startAnimation(shake)
        etPassword.startAnimation(shake)
        etPassword.text.clear()
    }
}
