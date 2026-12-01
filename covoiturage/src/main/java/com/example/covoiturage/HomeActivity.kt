package com.example.covoiturage

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Accueil : recherche d'un trajet (Spinners de villes), publication, réservations.
 */
class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        title = getString(R.string.app_name)

        findViewById<TextView>(R.id.tvAvatar).text = Session.nom.take(1).uppercase()
        findViewById<TextView>(R.id.tvHello).text = "Bonjour ${Session.nom.substringBefore(' ')}"
        findViewById<TextView>(R.id.tvRole).text = "${Session.role} · ${Session.telephone}"

        // Villes lues depuis assets/villes.json
        val villes = listOf(CovoitDB.TOUTES) + lireVilles(this)
        val spFrom = findViewById<Spinner>(R.id.spFrom)
        val spTo = findViewById<Spinner>(R.id.spTo)
        spFrom.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, villes)
        spTo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, villes)

        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            val intent = Intent(this, TripsActivity::class.java).apply {
                putExtra("depart", spFrom.selectedItem.toString())
                putExtra("arrivee", spTo.selectedItem.toString())
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnPublish).setOnClickListener {
            if (Session.role != "Conducteur") {
                Toast.makeText(this, "Seuls les conducteurs peuvent proposer un trajet", Toast.LENGTH_LONG).show()
            } else {
                startActivity(Intent(this, PublishTripActivity::class.java))
            }
        }

        findViewById<Button>(R.id.btnReservations).setOnClickListener {
            startActivity(Intent(this, ReservationsActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            getSharedPreferences(LoginActivity.PREFS, MODE_PRIVATE).edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Android 13+ : permission pour la notification de confirmation de réservation
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }
}
