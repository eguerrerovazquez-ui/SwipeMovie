package com.example.swipemovie.modelos

import com.google.gson.annotations.SerializedName

data class PeliculaDetalle(
    val id: Int,
    val title: String,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val nota: Double,
    @SerializedName("release_date") val fechaEstreno: String?,
    val runtime: Int?,
    val genres: List<Genero>,
    val credits: Creditos?
)
