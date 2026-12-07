package com.example.swipemovie

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class inicio : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inicio_layout)

        // Recojo los elementos del XML
        val etCodigo = findViewById<EditText>(R.id.etCodigo)
        val etApodo = findViewById<EditText>(R.id.etApodo)
        val btnInvitado = findViewById<Button>(R.id.btnInvitado)
        val btnCrearSala = findViewById<Button>(R.id.btnCrearSala)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        // Compruebo los datos del invitado
        btnInvitado.setOnClickListener {

            val codigo = etCodigo.text.toString()
            val apodo = etApodo.text.toString()

            if (codigo.isBlank() || apodo.isBlank()) {
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()

            } else if (codigo.length != 6) {
                Toast.makeText(this, "El codigo debe tener 6 numeros", Toast.LENGTH_SHORT).show()

            } else {
                Toast.makeText(this, "Bienvenido $apodo", Toast.LENGTH_SHORT).show()
            }
        }

        // Boton para crear una sala
        btnCrearSala.setOnClickListener {
            Toast.makeText(this, "Crear nueva sala", Toast.LENGTH_SHORT).show()
        }

        // Paso a la pantalla de login
        tvLogin.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }
    }
}