package com.example.securemotion

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val storage = StorageManager(this)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val savedName = storage.getUsername()
        if (savedName != "Usuario") {
            etUsername.setText(savedName)
        }

        btnLogin.setOnClickListener {
            val name = etUsername.text.toString().trim()
            if (name.isEmpty()) {
                etUsername.error = "Ingresa tu nombre de usuario"
                Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            storage.saveUsername(name)
            storage.addEvent(
                AlarmEvent(
                    type = "Sesión iniciada",
                    detail = "Usuario: $name",
                    timestamp = AlarmEvent.nowFormatted()
                )
            )

            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("EXTRA_USERNAME", name)
            startActivity(intent)
        }
    }
}