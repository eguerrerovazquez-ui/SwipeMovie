package com.example.swipemovie.modelos

import android.content.Context

object Sesion {
    var codigoSala = ""
    var apodo = ""

    private fun prefs(context: Context) =
        context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(context: Context) {
        prefs(context).edit()
            .putString("codigo_sala", codigoSala)
            .putString("apodo", apodo)
            .apply()
    }

    fun cargar(context: Context) {
        codigoSala = prefs(context).getString("codigo_sala", "") ?: ""
        apodo = prefs(context).getString("apodo", "") ?: ""
    }

    fun borrarCodigo(context: Context) {
        codigoSala = ""
        prefs(context).edit().remove("codigo_sala").apply()
    }
}