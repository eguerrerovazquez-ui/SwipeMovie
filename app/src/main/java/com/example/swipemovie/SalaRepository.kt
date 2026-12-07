package com.example.swipemovie

// guardar los géneros de los usuarios
object SalaRepository {

    // máximo generos que el usuario puede guardar
    const val MAX_GENEROS = 3

    // ids de TMDB de los géneros votados (los leen Descubrir y Perfil)
    val generosVotados = mutableListOf<Int>()

    // borrar los géneros (se usa al pulsar "Salir de la sala")
    fun limpiar() {
        generosVotados.clear()
    }
}