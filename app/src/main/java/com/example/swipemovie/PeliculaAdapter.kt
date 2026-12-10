package com.example.swipemovie

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.swipemovie.databinding.ItemCardBinding
import com.example.swipemovie.modelos.Generos

class PeliculaAdapter(private val peliculas: List<Pelicula>) :
    RecyclerView.Adapter<PeliculaAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = peliculas.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pelicula = peliculas[position]

        val generos = pelicula.generos.take(3).map { Generos.nombre(it) }.joinToString(" • ")

        holder.binding.tituloPeli.text = pelicula.titulo

        holder.binding.puntuacionPeli.text = "%.1f".format(pelicula.nota)

        holder.binding.resumenPeli.text = "${pelicula.anio} – $generos"

        Glide.with(holder.binding.imagenPeli)
            .load(pelicula.posterUrl)
            .into(holder.binding.imagenPeli)
    }
}