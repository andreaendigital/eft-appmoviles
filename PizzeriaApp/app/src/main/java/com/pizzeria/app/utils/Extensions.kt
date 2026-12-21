package com.pizzeria.app.utils

import android.view.View
import android.view.animation.AnimationUtils
import com.pizzeria.app.R

/**
 * Colección de extensiones de utilidad para la capa UI.
 */

/** Aplica fade-in y hace visible la vista. */
fun View.mostrarConFade() {
    if (visibility == View.VISIBLE) return
    val anim = AnimationUtils.loadAnimation(context, R.anim.fade_in)
    visibility = View.VISIBLE
    startAnimation(anim)
}

/** Aplica fade-out y oculta la vista. */
fun View.ocultarConFade() {
    if (visibility == View.GONE) return
    val anim = AnimationUtils.loadAnimation(context, R.anim.fade_out)
    startAnimation(anim)
    visibility = View.GONE
}

/** Valida que un String no esté vacío ni en blanco. */
fun String.esValido(): Boolean = isNotBlank()

/** Capitaliza la primera letra de cada palabra. */
fun String.capitalizarPalabras(): String =
    split(" ").joinToString(" ") { palabra ->
        palabra.replaceFirstChar { it.uppercaseChar() }
    }

/** Formatea un número como precio en pesos chilenos. */
fun Double.comoMoneda(): String {
    val formato = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("es", "CL"))
    return formato.format(this)
}
