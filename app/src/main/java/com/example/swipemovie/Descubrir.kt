package com.example.swipemovie

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.swipemovie.databinding.DescubrirLayoutBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.example.swipemovie.modelos.Generos

class DescubrirActivity : AppCompatActivity() {

    companion object {
        private const val URL_POSTER = "https://image.tmdb.org/t/p/w500"
    }

    private lateinit var binding: DescubrirLayoutBinding

    // Peliculas que llegan de la API
    private var lista: List<Pelicula> = emptyList()

    var posicion = 0
    var inicioX = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DescubrirLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvTitulo.text = "Cargando..."
        binding.tvDatos.text = ""

        // Pido las peliculas a la API con los generos que votaron en la sala
        cargarPeliculas()

        // Botones de votar
        binding.btnMeGusta.setOnClickListener { meGusta() }
        binding.btnDescartar.setOnClickListener { descartar() }

        // Boton de informacion y tarjeta: abro el detalle
        binding.btnInfo.setOnClickListener { abrirDetallePelicula() }
        binding.tarjetaPelicula.setOnClickListener { abrirDetallePelicula() }

        // Compruebo hacia donde deslizo la pelicula
        binding.tarjetaPelicula.setOnTouchListener { vista, evento ->

            if (evento.action == MotionEvent.ACTION_DOWN) {
                inicioX = evento.rawX
            }

            if (evento.action == MotionEvent.ACTION_UP) {

                val distancia = evento.rawX - inicioX

                if (distancia > 100) {
                    meGusta()

                } else if (distancia < -100) {
                    descartar()

                } else if (distancia > -10 && distancia < 10) {
                    vista.performClick()
                }
            }

            true
        }
    }

    // Llamo a TMDB fuera del hilo principal y, cuando llega, pinto la primera
    private fun cargarPeliculas() {
        lifecycleScope.launch {
            val resultado = withContext(Dispatchers.IO) { pedirPeliculas() }

            if (resultado == null) {
                Toast.makeText(this@DescubrirActivity, "No se pudieron cargar las peliculas", Toast.LENGTH_LONG).show()
                binding.tvTitulo.text = "Sin conexion"
            } else if (resultado.isEmpty()) {
                binding.tvTitulo.text = "No hay peliculas"
            } else {
                lista = resultado
                posicion = 0
                mostrarPelicula()
            }
        }
    }

    // Llamada a /discover/movie. Devuelve null si falla
    private fun pedirPeliculas(): List<Pelicula>? {
        try {
            // Generos votados separados por | (cualquiera de ellos). %7C es el |
            val generos = SalaRepository.generosVotados.joinToString("%7C")

            var direccion = "https://api.themoviedb.org/3/discover/movie" +
                    "?language=es-ES&sort_by=popularity.desc&page=1"
            if (generos.isNotEmpty()) {
                direccion += "&with_genres=$generos"
            }

            val conexion = URL(direccion).openConnection() as HttpURLConnection
            // El token va en la cabecera, no en la URL
            conexion.setRequestProperty("Authorization", "Bearer ${BuildConfig.TMDB_TOKEN}")
            conexion.setRequestProperty("accept", "application/json")
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000

            val texto = conexion.inputStream.bufferedReader().use { it.readText() }
            conexion.disconnect()

            // Recorro los resultados y creo un Pelicula por cada uno
            val resultados = JSONObject(texto).getJSONArray("results")
            val peliculas = mutableListOf<Pelicula>()

            for (i in 0 until resultados.length()) {
                val p = resultados.getJSONObject(i)

                val generosPelicula = mutableListOf<Int>()
                val ids = p.getJSONArray("genre_ids")
                for (j in 0 until ids.length()) {
                    generosPelicula.add(ids.getInt(j))
                }

                val poster = if (p.isNull("poster_path")) "" else URL_POSTER + p.getString("poster_path")

                peliculas.add(
                    Pelicula(
                        id = p.getInt("id"),
                        titulo = p.getString("title"),
                        anio = p.optString("release_date", "").take(4).toIntOrNull() ?: 0,
                        duracionMin = 0, // no viene en la lista, solo en /movie/{id}
                        nota = p.optDouble("vote_average", 0.0),
                        posterUrl = poster,
                        generos = generosPelicula
                    )
                )
            }
            return peliculas

        } catch (e: Exception) {
            return null
        }
    }

    // Pelicula que se esta mostrando (null si aun no han llegado)
    private fun peliculaActual(): Pelicula? = lista.getOrNull(posicion)

    // Pinto la tarjeta con la pelicula actual
    fun mostrarPelicula() {
        val pelicula = peliculaActual() ?: return

        // Primer genero votado que tenga la peli; si no, el primero que tenga; si no, vacio
        val idGenero = pelicula.generos.firstOrNull { it in SalaRepository.generosVotados }
            ?: pelicula.generos.firstOrNull()
        val textoGenero = if (idGenero != null) Generos.nombre(idGenero) else ""

        binding.tvTitulo.text = pelicula.titulo
        binding.tvDatos.text = listOf(
            if (pelicula.anio > 0) pelicula.anio.toString() else "",
            textoGenero
        ).filter { it.isNotEmpty() }.joinToString(" · ")

        Glide.with(this).load(pelicula.posterUrl).into(binding.imgPelicula)
    }

    // Deslizar a la derecha: guardo la peli en me gusta y paso a la siguiente
    fun meGusta() {
        val pelicula = peliculaActual() ?: return
        DescubrirRepository.darMeGusta(pelicula)
        siguientePelicula()
    }

    // Deslizar a la izquierda: sumo una descartada y paso a la siguiente
    fun descartar() {
        if (peliculaActual() == null) return
        DescubrirRepository.descartar()
        siguientePelicula()
    }

    // Paso a la siguiente; si se acaban, me voy a Perfil
    fun siguientePelicula() {
        posicion++

        if (posicion >= lista.size) {
            startActivity(Intent(this, PerfilActivity::class.java))
            finish() // "atras" no vuelve al mazo vacio
        } else {
            mostrarPelicula()
        }
    }

    // Abro el detalle: lo unico que viaja por Intent es el id
    fun abrirDetallePelicula() {
        val pelicula = peliculaActual() ?: return
        startActivity(DetalleActivity.newIntent(this, pelicula.id))
    }
}