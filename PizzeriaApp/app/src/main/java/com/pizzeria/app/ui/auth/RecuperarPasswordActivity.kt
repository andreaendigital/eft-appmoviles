package com.pizzeria.app.ui.auth

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.pizzeria.app.R

class RecuperarPasswordActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    private lateinit var etEmailRecuperar: EditText
    private lateinit var btnEnviarEnlace: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_password)

        etEmailRecuperar = findViewById(R.id.etEmailRecuperar)
        btnEnviarEnlace  = findViewById(R.id.btnEnviarEnlace)
        progressBar      = findViewById(R.id.progressBarRecuperar)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        findViewById<View>(R.id.layoutRecuperar).startAnimation(fadeIn)

        viewModel.resultadoRecuperar.observe(this) { resultado ->
            if (resultado.exito) {
                Toast.makeText(this, resultado.datos, Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, resultado.error ?: "Error", Toast.LENGTH_LONG).show()
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            btnEnviarEnlace.isEnabled = !cargando
        }

        btnEnviarEnlace.setOnClickListener {
            val email = etEmailRecuperar.text.toString()
            if (email.isBlank()) {
                etEmailRecuperar.error = "Ingresa tu email"
            } else {
                viewModel.recuperarPassword(email)
            }
        }

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Recuperar contraseña"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
