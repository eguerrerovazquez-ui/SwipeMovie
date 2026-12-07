package com.example.swipemovie

import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class Descubrir : AppCompatActivity() {

    // Clase para guardar las peliculas
    data class Pelicula(
        val titulo: String,
        val datos: String,
        val descripcion: String
    )

    // Lista de peliculas de prueba
    val peliculas = listOf(
        Pelicula("Interstellar", "2014 - Ciencia ficcion", "Un viaje por el espacio"),
        Pelicula("Gladiator", "2000 - Accion", "Un gladiador lucha por su libertad"),
        Pelicula("Origen", "2010 - Ciencia ficcion", "Una historia sobre los sueños"),
        Pelicula("Titanic", "1997 - Romance", "Una historia de amor en un barco")
    )

    var posicion = 0
    var likes = 0
    var inicioX = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.descubrir_layout)

        // Recojo los elementos del XML
        val btnMeGusta = findViewById<Button>(R.id.btnMeGusta)
        val btnDescartar = findViewById<Button>(R.id.btnDescartar)
        val btnInfo = findViewById<Button>(R.id.btnInfo)
        val btnSala = findViewById<Button>(R.id.btnSala)
        val btnPerfil = findViewById<Button>(R.id.btnPerfil)
        val tarjeta = findViewById<LinearLayout>(R.id.tarjetaPelicula)

        // Muestro la primera pelicula
        mostrarPelicula()

        // Boton de me gusta
        btnMeGusta.setOnClickListener {
            meGusta()
        }

        // Boton para pasar de pelicula
        btnDescartar.setOnClickListener {
            siguientePelicula()
        }

        // Boton para ver la informacion
        btnInfo.setOnClickListener {
            mostrarInformacion()
        }

        // Si pulso la tarjeta muestro la informacion
        tarjeta.setOnClickListener {
            mostrarInformacion()
        }

        // Compruebo hacia donde deslizo la pelicula
        tarjeta.setOnTouchListener { vista, evento ->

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

        // Pendiente de conectar con mis compañeros
        btnSala.setOnClickListener {
            Toast.makeText(this, "Sala pendiente", Toast.LENGTH_SHORT).show()
        }

        btnPerfil.setOnClickListener {
            Toast.makeText(this, "Perfil pendiente", Toast.LENGTH_SHORT).show()
        }
    }

    // Muestro la pelicula actual
    fun mostrarPelicula() {

        val tvTitulo = findViewById<TextView>(R.id.tvTitulo)
        val tvDatos = findViewById<TextView>(R.id.tvDatos)
        val tvLikes = findViewById<TextView>(R.id.tvLikes)

        tvTitulo.text = peliculas[posicion].titulo
        tvDatos.text = peliculas[posicion].datos
        tvLikes.text = "♥ $likes Me gusta"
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

    // Muestro la descripcion de la pelicula
    fun mostrarInformacion() {

        AlertDialog.Builder(this)
            .setTitle(peliculas[posicion].titulo)
            .setMessage(peliculas[posicion].descripcion)
            .setPositiveButton("Cerrar", null)
            .show()
    }
}