package com.example.swipemovie

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.swipemovie.databinding.LoginLayoutBinding

class Login : AppCompatActivity() {

    private lateinit var binding: LoginLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Cargo el diseño de la pantalla de login
        binding = LoginLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ajusto la pantalla a las barras del movil
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // Compruebo los datos al pulsar el boton entrar
        binding.btnEntrar.setOnClickListener {

            if (binding.etEmail.text.isEmpty() || binding.etPassword.text.isEmpty()) {
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()

            } else {
                // De momento el inicio de sesion es de prueba
                Toast.makeText(this, "Inicio de sesion de prueba", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        // Cierro el login para volver a la pantalla anterior
        binding.btnVolver.setOnClickListener {
            finish()
        }
    }
}