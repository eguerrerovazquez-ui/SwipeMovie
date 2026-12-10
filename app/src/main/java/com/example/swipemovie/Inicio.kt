package com.example.swipemovie

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.swipemovie.databinding.InicioLayoutBinding
import com.example.swipemovie.modelos.Sesion

class InicioActivity : AppCompatActivity() {

    // Con el binding accedo a los elementos del XML sin findViewById
    private lateinit var binding: InicioLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = InicioLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cargo la sesion guardada y relleno los campos
        Sesion.cargar(this)
        binding.etCodigo.setText(Sesion.codigoSala)
        binding.etApodo.setText(Sesion.apodo)

        // Compruebo los datos del invitado
        binding.btnInvitado.setOnClickListener {

            val codigo = binding.etCodigo.text.toString().replace(" ", "")
            val apodo = binding.etApodo.text.toString().trim()

            if (codigo.isEmpty() || apodo.isEmpty()) {
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()

            } else if (codigo.length != 6) {
                Toast.makeText(this, "El codigo debe tener 6 numeros", Toast.LENGTH_SHORT).show()

            } else {
                // Guardo la sesion y abro la sala
                Sesion.codigoSala = codigo
                Sesion.apodo = apodo
                Sesion.guardar(this)

                startActivity(Intent(this, SalaActivity::class.java))
            }
        }

        // Boton para crear una sala
        binding.btnCrearSala.setOnClickListener {
            Toast.makeText(this, "Crear nueva sala", Toast.LENGTH_SHORT).show()
        }

        // Paso a la pantalla de login
        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
        }
    }
}