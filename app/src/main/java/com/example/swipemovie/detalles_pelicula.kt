package com.example.swipemovie

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import com.example.swipemovie.databinding.ActivityDetallesPeliculaBinding
import com.example.swipemovie.databinding.ObjetoActorBinding

class detalles_pelicula : AppCompatActivity() {
    private lateinit var binding: ActivityDetallesPeliculaBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetallesPeliculaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnVolver.setOnClickListener {
            finish()
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val idPelicula = intent.getIntExtra("id", 299534)

        lifecycleScope.launch {
            try {
                val pelicula = RetrofitClient.api.detalle(idPelicula)
                val generos = pelicula.genres[0].name

                binding.txtTitulo.text = pelicula.title.uppercase()
                binding.txtSinopsis.text = pelicula.overview
                binding.rating.text = "⭐ " + String.format("%.1f", pelicula.nota)
                binding.txtGenero1.text = generos

                val anio = pelicula.fechaEstreno?.take(4)
                val duracion = pelicula.runtime?.takeIf { it > 0 }?.let { "${it / 60} h ${it % 60} min" }
                binding.txtInfo.text = listOfNotNull(anio, duracion).joinToString(" · ")

                Glide.with(this@detalles_pelicula)
                    .load("https://image.tmdb.org/t/p/w1280${pelicula.backdropPath}")
                    .into(binding.imgFondo)

                Glide.with(this@detalles_pelicula)
                    .load("https://image.tmdb.org/t/p/w500${pelicula.posterPath}")
                    .into(binding.imgPoster)

                binding.contenedorElenco.removeAllViews()

                pelicula.credits?.cast?.take(15)?.forEach { actor ->
                    val item = ObjetoActorBinding.inflate(layoutInflater, binding.contenedorElenco, false)

                    item.txtNombreActor.text = actor.name
                    item.txtPersonaje.text = actor.character

                    Glide.with(this@detalles_pelicula)
                        .load("https://image.tmdb.org/t/p/w185${actor.fotoPath}")
                        .into(item.imgActor)

                    binding.contenedorElenco.addView(item.root)
                }

            } catch (e: Exception) {
                Log.e("TMDB", "Error al cargar la película", e)
            }
        }
    }
}