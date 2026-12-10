package com.example.swipemovie

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.swipemovie.databinding.ActivityPerfilBinding
import com.example.swipemovie.modelos.Generos
import com.example.swipemovie.modelos.Sesion
import com.google.android.material.chip.Chip

class PerfilActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.inicial.text = Sesion.apodo.trim().firstOrNull()?.uppercase() ?: "?"

        binding.apodo.text = Sesion.apodo

        binding.chipInvitado.text = getString(R.string.invitado_sala, Sesion.codigoSala.chunked(3).joinToString(" "))

        binding.totalMeGusta.text = DescubrirRepository.totalMeGusta().toString()

        binding.totalDescartadas.text = DescubrirRepository.totalDescartadas().toString()

        val lista = DescubrirRepository.listaMeGusta()

        if (lista.isEmpty()) {
            binding.listaPelis.visibility = View.GONE
            binding.textoSinMeGusta.visibility = View.VISIBLE
        } else {
            binding.listaPelis.adapter = PeliculaAdapter(lista)
        }

        val generos = SalaRepository.generosVotados

        if (generos.isEmpty()) {
            binding.chipsGenerosVotados.visibility = View.GONE
            binding.textoSinGeneros.visibility = View.VISIBLE
        } else {
            generos.map { Generos.nombre(it) }.forEach { nombre ->
                val chip = layoutInflater.inflate(
                    R.layout.chip_genero, binding.chipsGenerosVotados, false
                ) as Chip
                chip.text = nombre
                binding.chipsGenerosVotados.addView(chip)
            }
        }

        binding.botonSalir.setOnClickListener {
            DescubrirRepository.limpiar()
            SalaRepository.limpiar()
            Sesion.borrarCodigo(this) // el apodo se mantiene
            val intent = Intent(this, InicioActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent) // borra la pila: "atrás" no vuelve a la sala
        }
    }
}