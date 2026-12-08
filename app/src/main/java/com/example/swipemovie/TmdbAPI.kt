package com.example.swipemovie;

import com.example.swipemovie.modelos.PeliculaDetalle;

import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbAPI {

    @GET("movie/{id}")
    suspend fun detalle(
        @Path("id") id: Int,
        @Query("language") idioma: String = "es-ES",
        @Query("append_to_response") extra: String = "credits"
    ): PeliculaDetalle
}
