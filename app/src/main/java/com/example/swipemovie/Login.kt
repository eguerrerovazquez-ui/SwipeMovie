package com.example.swipemovie

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Cargo el diseño de la pantalla de login
        setContentView(R.layout.login_layout)

        // Ajusto la pantalla a las barras del movil
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginMain)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // Recojo el correo y la contraseña del XML
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        // Recojo los botones
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // Compruebo los datos al pulsar el boton entrar
        btnEntrar.setOnClickListener {

            if (etEmail.text.isEmpty() || etPassword.text.isEmpty()) {
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()

            } else {
                // De momento el inicio de sesion es de prueba
                Toast.makeText(this, "Inicio de sesion de prueba", Toast.LENGTH_SHORT).show()

                // Vuelvo a la pantalla de inicio
                finish()
            }
        }

        // Cierro el login para volver a la pantalla anterior
        btnVolver.setOnClickListener {
            finish()
        }
    }
}