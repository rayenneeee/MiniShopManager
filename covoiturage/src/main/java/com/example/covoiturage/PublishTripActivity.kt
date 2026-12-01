package com.example.covoiturage

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

/**
 * Publication d'un trajet par un conducteur (DatePicker, TimePicker, validation, SQLite).
 */
class PublishTripActivity : AppCompatActivity() {

    private var date = ""
    private var heure = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_publish)
        title = getString(R.string.publish_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val villes = lireVilles(this)
        val spFrom = findViewById<Spinner>(R.id.spPubFrom)
        val spTo = findViewById<Spinner>(R.id.spPubTo)
        spFrom.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, villes)
        spTo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, villes)
        if (villes.size > 5) spTo.setSelection(5)

        val btnDate = findViewById<Button>(R.id.btnDate)
        val btnTime = findViewById<Button>(R.id.btnTime)
        val cal = Calendar.getInstance()

        btnDate.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                date = "%02d/%02d/%04d".format(d, m + 1, y)
                btnDate.text = date
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }
                .show()
        }
        btnTime.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                heure = "%02d:%02d".format(h, min)
                btnTime.text = heure
            }, 8, 0, true).show()
        }

        findViewById<Button>(R.id.btnPublishConfirm).setOnClickListener {
            val depart = spFrom.selectedItem.toString()
            val arrivee = spTo.selectedItem.toString()
            val places = findViewById<EditText>(R.id.etSeats).text.toString().toIntOrNull()
            val prix = findViewById<EditText>(R.id.etPrice).text.toString().replace(',', '.').toDoubleOrNull()

            val erreur = when {
                depart == arrivee -> "Le départ et l'arrivée doivent être différents"
                date.isEmpty() -> "Choisissez une date"
                heure.isEmpty() -> "Choisissez une heure"
                places == null || places !in 1..8 -> "Nombre de places entre 1 et 8"
                prix == null || prix < 0 -> "Prix invalide"
                else -> null
            }
            if (erreur != null) {
                Toast.makeText(this, erreur, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val id = CovoitDB(this).publier(
                Trajet(
                    depart = depart, arrivee = arrivee, date = date, heure = heure,
                    places = places!!, prix = prix!!,
                    conducteur = Session.nom, telephone = Session.telephone
                )
            )
            if (id != -1L) {
                Toast.makeText(this, "Trajet publié !", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
