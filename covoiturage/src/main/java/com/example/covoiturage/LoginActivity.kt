package com.example.covoiturage

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Connexion avec choix du rôle (Passager / Conducteur) et "Se souvenir de moi".
 */
class LoginActivity : AppCompatActivity() {

    companion object {
        const val PREFS = "CovoitPrefs"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        // Restauration des préférences
        if (prefs.getBoolean("REMEMBER", false)) {
            etName.setText(prefs.getString("NOM", ""))
            etPhone.setText(prefs.getString("TEL", ""))
            rgRole.check(if (prefs.getString("ROLE", "") == "Conducteur") R.id.rbDriver else R.id.rbPassenger)
            cbRemember.isChecked = true
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val nom = etName.text.toString().trim()
            val tel = etPhone.text.toString().trim()
            when {
                nom.length < 2 -> etName.error = "Nom obligatoire"
                tel.length != 8 -> etPhone.error = "Numéro à 8 chiffres"
                else -> {
                    val role = if (rgRole.checkedRadioButtonId == R.id.rbDriver) "Conducteur" else "Passager"
                    Session.nom = nom
                    Session.telephone = tel
                    Session.role = role

                    val editor = prefs.edit()
                    if (cbRemember.isChecked) {
                        editor.putString("NOM", nom).putString("TEL", tel)
                            .putString("ROLE", role).putBoolean("REMEMBER", true)
                    } else {
                        editor.clear()
                    }
                    editor.apply()

                    Toast.makeText(this, "Bienvenue $nom !", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }
            }
        }
    }
}
