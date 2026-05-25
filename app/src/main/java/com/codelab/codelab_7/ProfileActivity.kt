package com.codelab.codelab_7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.google.android.material.button.MaterialButton
import androidx.core.content.edit

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Leer sesión guardada en SharedPreferences
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val name = prefs.getString("name", null)
        val email = prefs.getString("email", null)
        val photo = prefs.getString("photo", null)

        // Si no hay sesión, regresar al login
        if (email == null) {
            Log.w("AuthDemo", "No hay sesión activa, regresando al login")
            backToLogin()
            return
        }

        Log.d("AuthDemo", "Perfil cargado: $email")

        findViewById<TextView>(R.id.tvGreeting).text = "¡Hola, $name!"
        findViewById<TextView>(R.id.tvEmail).text = email
        findViewById<TextView>(R.id.tvId).text = "ID: ${email.take(20)}..."

        // Cargar foto con Glide
        Glide.with(this)
            .load(photo)
            .apply(RequestOptions().transform(CircleCrop()))
            .placeholder(android.R.drawable.ic_menu_myplaces)
            .into(findViewById<ImageView>(R.id.ivAvatar))

        // Cerrar sesión
        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            getSharedPreferences("auth", MODE_PRIVATE).edit {clear()}
            backToLogin()
        }
    }

    private fun backToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}