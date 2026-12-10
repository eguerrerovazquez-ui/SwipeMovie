package com.example.swipemovie.modelos

object Generos {
    private val nombres = mapOf(28 to "Acción", 35 to "Comedia", 27 to "Terror", 878 to "Ciencia ficción", 18 to "Drama", 16 to "Animación", 10749 to "Romance", 53 to "Thriller")
    fun nombre(id: Int): String = nombres[id] ?: "Otro"
}