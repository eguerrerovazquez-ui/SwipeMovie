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

class detalles_pelicula : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalles_pelicula)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val idPelicula = intent.getIntExtra("id", 1137888)

        lifecycleScope.launch {
            try {
                val pelicula = RetrofitClient.api.detalle(idPelicula)
                val generos = pelicula.genres[0].name

                findViewById<TextView>(R.id.txtTitulo).text = pelicula.title.uppercase()
                findViewById<TextView>(R.id.txtSinopsis).text = pelicula.overview
                findViewById<TextView>(R.id.rating).text = "⭐ " + String.format("%.1f", pelicula.nota)
                findViewById<TextView>(R.id.txtGenero1).text = generos

                val anio = pelicula.fechaEstreno?.take(4)
                val duracion = pelicula.runtime?.takeIf { it > 0 }?.let { "${it / 60} h ${it % 60} min" }
                findViewById<TextView>(R.id.txtInfo).text = listOfNotNull(anio, duracion).joinToString(" · ")

                Glide.with(this@detalles_pelicula)
                    .load("https://image.tmdb.org/t/p/w1280${pelicula.backdropPath}")
                    .into(findViewById(R.id.imgFondo))

                Glide.with(this@detalles_pelicula)
                    .load("https://image.tmdb.org/t/p/w500${pelicula.posterPath}")
                    .into(findViewById(R.id.imgPoster))

                val contenedor = findViewById<LinearLayout>(R.id.contenedorElenco)
                contenedor.removeAllViews()

                pelicula.credits?.cast?.take(15)?.forEach { actor ->
                    val item = layoutInflater.inflate(R.layout.objeto_actor, contenedor, false)

                    item.findViewById<TextView>(R.id.txtNombreActor).text = actor.name
                    item.findViewById<TextView>(R.id.txtPersonaje).text = actor.character

                    Glide.with(this@detalles_pelicula)
                        .load("https://image.tmdb.org/t/p/w185${actor.fotoPath}")
                        .into(item.findViewById(R.id.imgActor))

                    contenedor.addView(item)
                }

            } catch (e: Exception) {
                Log.e("TMDB", "Error al cargar la película", e)
            }
        }
    }
}