package com.example.swipemovie

// guardar los géneros de los usuarios
object SalaRepository {

    // máximo generos que el usuario puede guardar
    const val MAX_GENEROS = 3

    // lista privada: las pantallas no la tocan directamente
    private val generos = mutableListOf<Int>()

    // ids de TMDB de los géneros votados (los leen Descubrir, Detalle y Perfil)
    // devuelve una copia para que nadie cambie la lista por error
    val generosVotados: List<Int> get() = generos.toList()

    // guarda los géneros elegidos en la sala (como mucho 3)
    fun guardarGeneros(ids: List<Int>) {
        generos.clear()
        generos.addAll(ids.take(MAX_GENEROS))
    }

    // borrar los géneros (se usa al pulsar "Salir de la sala")
    fun limpiar() {
        generos.clear()
    }
}