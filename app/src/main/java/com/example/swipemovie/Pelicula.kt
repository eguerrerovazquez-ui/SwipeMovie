package com.example.swipemovie
data class Pelicula(
    val id: Int,
    val titulo: String,
    val anio: Int,
    val duracionMin: Int, // ver la nota para la API (apartado 5)
    val nota: Double,
    val posterUrl: String,
    val generos: List<Int> // ids de TMDB, por ejemplo [53, 18]
)

