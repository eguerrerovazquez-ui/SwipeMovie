package com.example.swipemovie

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.swipemovie.databinding.ActivitySalaBinding

class SalaActivity : AppCompatActivity() {

    companion object {

        // clave para pasar el código de sala
        private const val EXTRA_CODIGO_SALA = "codigo_sala"

        // clave para pasar el apodo del usuario
        private const val EXTRA_APODO = "apodo"

        // segundos que dura la votación
        private const val TIEMPO_VOTACION = 30

        // prepara el intent para abrir la pantalla con el codigo de sala y el apodo
        fun newIntent(context: Context, codigoSala: String, apodo: String): Intent {
            val intent = Intent(context, SalaActivity::class.java)
            intent.putExtra(EXTRA_CODIGO_SALA, codigoSala)
            intent.putExtra(EXTRA_APODO, apodo)
            return intent
        }
    }

    // acceso a todas las vistas del XML activity_sala
    private lateinit var binding: ActivitySalaBinding

    // código de la sala que nos llega desde la pantalla anterior
    private lateinit var codigoSala: String

    // apodo del usuario que nos llega desde la pantalla anterior
    private lateinit var apodo: String

    // cada CheckBox con el id de su género en TMDB
    private lateinit var generos: Map<CheckBox, Int>

    // cuenta atrás de la votación (null hasta que empieza)
    private var temporizador: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // cargamos la pantalla con View Binding
        binding = ActivitySalaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // adaptamos la pantalla a las barras del móvil, manteniendo los 20dp de margen
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val margen = (20 * resources.displayMetrics.density).toInt()

            v.setPadding(
                systemBars.left + margen,
                systemBars.top + margen,
                systemBars.right + margen,
                systemBars.bottom + margen
            )
            insets
        }

        // recuperamos el código de sala del Intent (si no llega, la app falla y se ve el error)
        codigoSala = requireNotNull(intent.getStringExtra(EXTRA_CODIGO_SALA))

        // recuperamos el apodo del Intent (si no llega, la app falla y se ve el error)
        apodo = requireNotNull(intent.getStringExtra(EXTRA_APODO))

        // mostramos el código separado en grupos de 3: "482913" -> "482 913"
        binding.textCodigoSala.text = codigoSala.chunked(3).joinToString(" ")

        // preparamos los géneros
        configurarGeneros()

        // preparamos los botones de la pantalla
        configurarBotones()

        // empezamos la cuenta atrás
        iniciarTemporizador()
    }

    // al cerrar la pantalla paramos el temporizador para que no siga funcionando
    override fun onDestroy() {
        super.onDestroy()
        temporizador?.cancel()
    }

    // relaciona cada CheckBox con su género y controla el máximo de 3
    private fun configurarGeneros() {

        // ids oficiales de los géneros en TMDB
        generos = mapOf(
            binding.checkAccion to 28,
            binding.checkComedia to 35,
            binding.checkTerror to 27,
            binding.checkCienciaFiccion to 878,
            binding.checkDrama to 18,
            binding.checkAnimacion to 16,
            binding.checkRomance to 10749,
            binding.checkThriller to 53
        )

        // recorremos los 8 géneros
        for ((check, idGenero) in generos) {

            // si ya estaba votado (por ejemplo, al volver desde el menú), lo dejamos marcado
            check.isChecked = SalaRepository.generosVotados.contains(idGenero)

            // al marcar o desmarcar un género
            check.setOnCheckedChangeListener { boton, marcado ->

                if (marcado) {
                    // si ya hay 3 votados, no dejamos marcar otro
                    if (SalaRepository.generosVotados.size >= SalaRepository.MAX_GENEROS) {
                        boton.isChecked = false
                        Toast.makeText(
                            this,
                            "Solo puedes elegir ${SalaRepository.MAX_GENEROS} géneros",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        SalaRepository.generosVotados.add(idGenero)
                    }
                } else {
                    // al desmarcar, lo quitamos de la lista
                    SalaRepository.generosVotados.remove(idGenero)
                }
            }
        }
    }

    // acciones de los botones de la pantalla
    private fun configurarBotones() {

        // botón atrás: cerramos la sala y volvemos a la pantalla anterior
        binding.botonAtras.setOnClickListener {
            finish()
        }

        // botón "¡Listo! Empezar a deslizar"
        binding.botonEmpezar.setOnClickListener {

            // hay que elegir al menos un género para poder recomendar películas
            if (SalaRepository.generosVotados.isEmpty()) {
                Toast.makeText(
                    this,
                    "Elige al menos un género",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // copiamos los géneros votados en un ArrayList para poder enviarlos en el Intent
                val generosElegidos = ArrayList(SalaRepository.generosVotados)

                // cuando DescubrirActivity esté en develop, cambiar el Toast por esta línea:
                // startActivity(DescubrirActivity.newIntent(this, codigoSala, apodo, generosElegidos))
                Toast.makeText(
                    this,
                    "$apodo enviaría los géneros: $generosElegidos",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // cuenta atrás de la votación
    private fun iniciarTemporizador() {

        // la barra va de 0 a 30 (un punto por segundo)
        binding.barraTiempo.max = TIEMPO_VOTACION
        mostrarTiempo(TIEMPO_VOTACION)

        // duración total en milisegundos y aviso cada segundo (1000 ms)
        temporizador = object : CountDownTimer(TIEMPO_VOTACION * 1000L, 1000L) {

            // se ejecuta cada segundo con el tiempo que queda
            override fun onTick(millisRestantes: Long) {
                // redondeamos hacia arriba para que empiece en 30 y no en 29
                val segundos = ((millisRestantes + 999) / 1000).toInt()
                mostrarTiempo(segundos)
            }

            // se ejecuta cuando llega a 0
            override fun onFinish() {
                mostrarTiempo(0)
                terminarVotacion()
            }
        }.start()
    }

    // actualiza el texto "0:18" y la barra amarilla
    private fun mostrarTiempo(segundos: Int) {
        binding.textTiempo.text = String.format("%d:%02d", segundos / 60, segundos % 60)
        binding.barraTiempo.progress = segundos
    }

    // cuando se acaba el tiempo ya no se pueden cambiar los géneros
    private fun terminarVotacion() {
        for (check in generos.keys) {
            check.isEnabled = false
        }

        Toast.makeText(
            this,
            "Se acabó el tiempo de votar",
            Toast.LENGTH_SHORT
        ).show()
    }
}