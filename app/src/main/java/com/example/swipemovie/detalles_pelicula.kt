package com.example.swipemovie

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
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

        val idPelicula = intent.getIntExtra("id", 695)

        lifecycleScope.launch {
            try {
                val pelicula = RetrofitClient.api.detalle(idPelicula)
                findViewById<TextView>(R.id.txtTitulo).text = pelicula.title.uppercase()
            } catch (e: Exception) {
                Log.e("TMDB", "Error al cargar la película", e)
            }
        }
    }
}