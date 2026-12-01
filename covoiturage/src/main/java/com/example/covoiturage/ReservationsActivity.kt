package com.example.covoiturage

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Réservations du passager connecté, avec annulation (les places sont rendues au trajet).
 */
class ReservationsActivity : AppCompatActivity() {

    private lateinit var db: CovoitDB
    private lateinit var adapter: ReservationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservations)
        title = getString(R.string.reservations_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = CovoitDB(this)
        adapter = ReservationAdapter(emptyList()) { r ->
            AlertDialog.Builder(this)
                .setTitle("Annuler la réservation ?")
                .setMessage("${r.trajet.depart} → ${r.trajet.arrivee} le ${r.trajet.date}")
                .setPositiveButton("Oui, annuler") { _, _ ->
                    db.annuler(r)
                    Toast.makeText(this, "Réservation annulée", Toast.LENGTH_SHORT).show()
                    charger()
                }
                .setNegativeButton("Non", null)
                .show()
        }
        val rv = findViewById<RecyclerView>(R.id.rvReservations)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        charger()
    }

    private fun charger() {
        val liste = db.reservations(Session.nom)
        adapter.mettreAJour(liste)
        findViewById<TextView>(R.id.tvResEmpty).visibility =
            if (liste.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
