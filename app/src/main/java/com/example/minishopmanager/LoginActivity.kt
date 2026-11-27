package com.example.minishopmanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Écran de connexion avec le pattern "Remember Me" (SharedPreferences).
 */
class LoginActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "MiniShopPrefs"
        const val KEY_USERNAME = "USERNAME"
        const val KEY_REMEMBER = "REMEMBER"
        const val EXTRA_USERNAME = "username"
    }

    private lateinit var prefs: SharedPreferences
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var cbRemember: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        title = getString(R.string.login_title)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        cbRemember = findViewById(R.id.cbRemember)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // Restauration des préférences sauvegardées
        etUsername.setText(prefs.getString(KEY_USERNAME, ""))
        cbRemember.isChecked = prefs.getBoolean(KEY_REMEMBER, false)

        btnLogin.setOnClickListener { connecter() }
    }

    private fun connecter() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        // Sauvegarde ou effacement selon la case "Se souvenir de moi"
        val editor = prefs.edit()
        if (cbRemember.isChecked) {
            editor.putString(KEY_USERNAME, username)
            editor.putBoolean(KEY_REMEMBER, true)
        } else {
            editor.clear()
        }
        editor.apply()

        Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show()

        // Intent explicite : Login -> Profil, avec passage du username
        val intent = Intent(this, ProfileActivity::class.java).apply {
            putExtra(EXTRA_USERNAME, username)
        }
        startActivity(intent)
        finish()
    }
}
