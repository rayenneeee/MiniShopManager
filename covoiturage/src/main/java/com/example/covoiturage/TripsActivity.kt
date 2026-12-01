package com.example.covoiturage

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Résultats de recherche (SQLite), rechargés à chaque retour sur l'écran.
 */
class TripsActivity : AppCompatActivity() {

    private lateinit var adapter: TripAdapter
    private lateinit var depart: String
    private lateinit var arrivee: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trips)
        title = getString(R.string.trips_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        depart = intent.getStringExtra("depart") ?: CovoitDB.TOUTES
        arrivee = intent.getStringExtra("arrivee") ?: CovoitDB.TOUTES

        adapter = TripAdapter(emptyList()) { t ->
            startActivity(Intent(this, TripDetailActivity::class.java).putExtra("trajet_id", t.id))
        }
        val rv = findViewById<RecyclerView>(R.id.rvTrips)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val trajets = CovoitDB(this).rechercher(depart, arrivee)
        adapter.mettreAJour(trajets)
        findViewById<TextView>(R.id.tvSummary).text =
            "$depart → $arrivee · ${trajets.size} trajet(s)"
        findViewById<TextView>(R.id.tvEmpty).visibility =
            if (trajets.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
