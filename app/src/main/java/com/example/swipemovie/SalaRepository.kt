package com.example.swipemovie

// guarda los géneros votados en la sala mientras la app está abierta
object SalaRepository {

    // máximo de géneros que se pueden votar
    const val MAX_GENEROS = 3

    // lista privada: las pantallas no la tocan directamente
    private val generos = mutableListOf<Int>()

    // devuelve una copia de los ids de TMDB votados (la leen Descubrir, Detalle y Perfil)
    val generosVotados: List<Int> get() = generos.toList()

    // guarda los géneros elegidos en la sala (como mucho 3)
    fun guardarGeneros(ids: List<Int>) {
        generos.clear()
        generos.addAll(ids.take(MAX_GENEROS))
    }

    // borra los géneros (se usa al pulsar "Salir de la sala")
    fun limpiar() = generos.clear()
}