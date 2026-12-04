package com.example.swipemovie

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Cargo el diseño de mi pantalla principal
        setContentView(R.layout.activity_main)

        // Ajusto la pantalla para que no se tape con las barras del movil
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // Recojo los campos de texto del XML
        val etCodigo = findViewById<EditText>(R.id.etCodigo)
        val etApodo = findViewById<EditText>(R.id.etApodo)

        // Recojo los botones y el texto del login
        val btnInvitado = findViewById<Button>(R.id.btnInvitado)
        val btnCrearSala = findViewById<Button>(R.id.btnCrearSala)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        // Compruebo los datos cuando se pulsa entrar como invitado
        btnInvitado.setOnClickListener {

            val codigo = etCodigo.text.toString()
            val apodo = etApodo.text.toString().trim()

            // Compruebo que los campos no esten vacios
            if (codigo.isEmpty() || apodo.isEmpty()) {
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()

                // Compruebo que el codigo tenga 6 numeros
            } else if (codigo.length != 6) {
                Toast.makeText(this, "El codigo debe tener 6 numeros", Toast.LENGTH_SHORT).show()

            } else {
                Toast.makeText(this, "Bienvenido $apodo", Toast.LENGTH_SHORT).show()
            }
        }

        // De momento muestro un mensaje hasta que tengamos la sala creada
        btnCrearSala.setOnClickListener {
            Toast.makeText(this, "Crear nueva sala", Toast.LENGTH_SHORT).show()
        }

        // Utilizo un Intent para abrir la pantalla de login
        tvLogin.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }
    }
}