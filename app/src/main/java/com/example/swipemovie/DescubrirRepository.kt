package com.example.swipemovie

object DescubrirRepository {
    private val meGusta = mutableListOf<Pelicula>()
    private var descartadas = 0
    fun darMeGusta(pelicula: Pelicula) { meGusta.add(pelicula) }
    fun descartar() { descartadas++ }
    fun listaMeGusta(): List<Pelicula> = meGusta.toList()
    fun totalMeGusta(): Int = meGusta.size
    fun totalDescartadas(): Int = descartadas
    fun limpiar() { meGusta.clear(); descartadas = 0 }

}