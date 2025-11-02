package com.example.voleiscore.utils

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.Fragment

/**
 * Extensões úteis para o projeto Vôlei Score
 */

/**
 * Extensão para Fragment para mostrar Toast mais facilmente
 */
fun Fragment.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    context?.let { Toast.makeText(it, message, duration).show() }
}

/**
 * Extensão para Context para mostrar Toast mais facilmente
 */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

/**
 * Extensão para String para verificar se é um nome válido
 */
fun String.isValidName(): Boolean {
    return this.isNotBlank() && this.trim().length >= 2
}

/**
 * Extensão para List<String> para converter em string separada por vírgulas
 */
fun List<String>.toCommaSeparatedString(): String {
    return this.filter { it.isNotBlank() }.joinToString(", ")
}

/**
 * Extensão para String para converter de string separada por vírgulas para lista
 */
fun String.fromCommaSeparatedString(): List<String> {
    return if (this.isBlank()) {
        emptyList()
    } else {
        this.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}
