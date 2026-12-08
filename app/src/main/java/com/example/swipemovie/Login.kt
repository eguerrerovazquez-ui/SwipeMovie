// Indica la carpeta (paquete) del proyecto donde está este archivo para poder encontrar la clase R
package com.example.swipemovie
// Importación de las herramientas básicas de Android necesarias para esta pantalla
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// Definición de la pantalla Login (hereda de AppCompatActivity para comportarse como una ventana)
class Login : AppCompatActivity() {
    // Metodo principal que se ejecuta automáticamente al abrirse esta pantalla
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Conecta este código Kotlin con su diseño visual (res/layout/login.xml)
        setContentView(R.layout.login)
        // Busca y guarda en variables las cajas de texto del XML usando sus IDs
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        // Busca el botón "Entrar" y programa qué ocurre cuando el usuario lo pulsa
        findViewById<Button>(R.id.btnEntrar).setOnClickListener {
            // Comprueba si el correo o la contraseña están vacíos
            if (etEmail.text.isEmpty() || etPassword.text.isEmpty()) {
                // Muestra un aviso flotante en la parte inferior de la pantalla
                Toast.makeText(this, "Rellena los campos", Toast.LENGTH_SHORT).show()
            } else {
                // Si ambos campos tienen texto, cierra esta pantalla y vuelve a la anterior
                finish()
            }
        }

        // Busca el botón "Volver" y programa que cierre esta pantalla al pulsarlo
        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }
}