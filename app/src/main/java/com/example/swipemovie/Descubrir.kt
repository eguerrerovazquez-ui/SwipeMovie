package com.example.swipemovie

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.swipemovie.databinding.DescubrirLayoutBinding

class DescubrirActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_CODIGO_SALA = "codigo_sala"

        fun newIntent(context: Context, codigoSala: String): Intent {
            val intent = Intent(context, DescubrirActivity::class.java)
            intent.putExtra(EXTRA_CODIGO_SALA, codigoSala)
            return intent
        }
    }

    private lateinit var binding: DescubrirLayoutBinding
    private lateinit var codigoSala: String

    var posicion = 0
    var likes = 0
    var inicioX = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Por si Android cerro la app y la reabre aqui
        binding = DescubrirLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // para coger el codigo de la sala
        codigoSala = Sesion.codigoSala

        // Muestro la Pelicula revisado
        mostrarPelicula()

        // Boton de me gusta
        binding.btnMeGusta.setOnClickListener {
            meGusta()
        }

        // Boton para pasar de pelicula
        binding.btnDescartar.setOnClickListener {
            siguientePelicula()
        }

        // Boton de informacion: abro el detalle
        binding.btnInfo.setOnClickListener {
            abrirDetallePelicula()
        }

        // Si pulso la tarjeta tambien abro el detalle
        binding.tarjetaPelicula.setOnClickListener {
            abrirDetallePelicula()
        }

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
                    siguientePelicula()

                } else if (distancia > -10 && distancia < 10) {
                    vista.performClick()
                }
            }

            true
        }

    }

    // Si vuelvo con REORDER_TO_FRONT no pasa por onCreate, asi que repinto aqui
    override fun onResume() {
        super.onResume()
        mostrarPelicula()
    }

    // Abro una pantalla del menu sin crear otra copia
    fun irA(destino: Intent) {
        destino.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        startActivity(destino)
    }

    // Muestro la pelicula actual
    fun mostrarPelicula() {
        binding.tvTitulo.text = peliculas[posicion].titulo
        binding.tvDatos.text = peliculas[posicion].datos
        binding.tvLikes.text = "♥ $likes Me gusta"
    }

    // Paso a la siguiente pelicula
    fun siguientePelicula() {
        posicion++

        if (posicion == peliculas.size) {
            posicion = 0
        }

        mostrarPelicula()
    }

    // Sumo un me gusta y cambio de pelicula
    fun meGusta() {
        likes++
        siguientePelicula()
    }

    // Abro el detalle de la pelicula actual
    fun abrirDetallePelicula() {
        abrirDetalle.launch(DetalleActivity.newIntent(this, peliculas[posicion].id))
    }

    // Guardo el voto que llega del detalle y avanzo
    fun registrarVoto(id: Int, meGusta: Boolean) {
        if (id != peliculas[posicion].id) return

        if (meGusta) {
            meGusta()
        } else {
            siguientePelicula()
        }
    }
}