package com.example.swipemovie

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

        // segundos que dura la votación
        private const val TIEMPO_VOTACION = 30
    }

    // acceso a todas las vistas del XML activity_sala
    private lateinit var binding: ActivitySalaBinding

    // cada CheckBox con el id de su género en TMDB
    private lateinit var generos: Map<CheckBox, Int>

    // géneros que el usuario va marcando (se guardan en SalaRepository al pulsar "Listo")
    private val generosSeleccionados = mutableListOf<Int>()

    // cuenta atrás de la votación (null hasta que empieza)
    private var temporizador: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // recuperamos el código y el apodo guardados por Inicio
        // (por si Android ha cerrado la app en segundo plano)
        Sesion.cargar(this)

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

        // si no hay código de sala no podemos seguir: volvemos a Inicio
        if (Sesion.codigoSala.isEmpty()) {
            Toast.makeText(this, "No hay código de sala", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // mostramos el código guardado en Sesion separado en grupos de 3: "482913" -> "482 913"
        binding.textCodigoSala.text = Sesion.codigoSala.chunked(3).joinToString(" ")

        // si ya había géneros votados (por ejemplo, al volver atrás desde Descubrir), los recuperamos
        generosSeleccionados.addAll(SalaRepository.generosVotados)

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

            // si ya estaba seleccionado, lo dejamos marcado
            check.isChecked = generosSeleccionados.contains(idGenero)

            // al marcar o desmarcar un género
            check.setOnCheckedChangeListener { boton, marcado ->

                if (marcado) {
                    // si ya hay 3 seleccionados, no dejamos marcar otro
                    if (generosSeleccionados.size >= SalaRepository.MAX_GENEROS) {
                        boton.isChecked = false
                        Toast.makeText(
                            this,
                            "Solo puedes elegir ${SalaRepository.MAX_GENEROS} géneros",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        generosSeleccionados.add(idGenero)
                    }
                } else {
                    // al desmarcar, lo quitamos de la lista
                    generosSeleccionados.remove(idGenero)
                }
            }
        }
    }

    // acciones de los botones de la pantalla
    private fun configurarBotones() {

        // botón atrás: cerramos la sala y volvemos a Inicio
        binding.botonAtras.setOnClickListener {
            finish()
        }

        // botón "¡Listo! Empezar a deslizar"
        binding.botonEmpezar.setOnClickListener {

            // hay que elegir al menos un género para poder recomendar películas
            if (generosSeleccionados.isEmpty()) {
                Toast.makeText(
                    this,
                    "Elige al menos un género",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // depositamos los géneros en SalaRepository: Descubrir los lee de ahí
                SalaRepository.guardarGeneros(generosSeleccionados)

                // cuando DescubrirActivity esté en develop, cambiar el Toast por estas dos líneas:
                // temporizador?.cancel()
                // startActivity(Intent(this, DescubrirActivity::class.java))
                Toast.makeText(
                    this,
                    "Géneros guardados: ${SalaRepository.generosVotados}",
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