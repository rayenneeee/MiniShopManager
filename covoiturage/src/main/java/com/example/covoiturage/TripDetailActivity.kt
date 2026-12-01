package com.example.covoiturage

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Détail d'un trajet : choix du nombre de places, réservation (transaction SQLite),
 * contact du conducteur par Intents implicites (appel, SMS), notification.
 */
class TripDetailActivity : AppCompatActivity() {

    private lateinit var db: CovoitDB
    private var trajetId = 0
    private var places = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip_detail)
        title = getString(R.string.detail_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = CovoitDB(this)
        trajetId = intent.getIntExtra("trajet_id", 0)

        findViewById<Button>(R.id.btnMinus).setOnClickListener {
            if (places > 1) places--
            afficher()
        }
        findViewById<Button>(R.id.btnPlus).setOnClickListener {
            val t = db.trajet(trajetId) ?: return@setOnClickListener
            if (places < t.places) places++
            afficher()
        }

        // Intents implicites : appel et SMS au conducteur
        findViewById<Button>(R.id.btnCall).setOnClickListener {
            val t = db.trajet(trajetId) ?: return@setOnClickListener
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${t.telephone}")))
        }
        findViewById<Button>(R.id.btnSms).setOnClickListener {
            val t = db.trajet(trajetId) ?: return@setOnClickListener
            val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${t.telephone}"))
            sms.putExtra("sms_body", "Bonjour, je suis intéressé(e) par votre trajet ${t.depart} → ${t.arrivee} du ${t.date}.")
            startActivity(sms)
        }

        findViewById<Button>(R.id.btnReserve).setOnClickListener { reserver() }
        afficher()
    }

    private fun afficher() {
        val t = db.trajet(trajetId) ?: return finish()
        PhotoLoader.charger(findViewById(R.id.ivDetailCity), photoVille(t.arrivee), android.R.color.transparent)
        findViewById<TextView>(R.id.tvRoute).text = "${t.depart} → ${t.arrivee}"
        findViewById<TextView>(R.id.tvWhen).text = "${t.date} à ${t.heure}"
        findViewById<TextView>(R.id.tvDetailPrice).text = "${formaterPrix(t.prix)} / place"
        findViewById<TextView>(R.id.tvDetailDriver).text = "${t.conducteur} · ${t.telephone}"
        findViewById<TextView>(R.id.tvDetailSeats).text =
            if (t.places == 0) "Trajet complet" else "${t.places} place(s) disponible(s)"
        if (t.places == 0) places = 0 else if (places == 0) places = 1
        findViewById<TextView>(R.id.tvQty).text = places.toString()
        findViewById<TextView>(R.id.tvTotal).text = "Total : ${formaterPrix(t.prix * places)}"
        findViewById<Button>(R.id.btnReserve).isEnabled = t.places > 0
    }

    private fun reserver() {
        val t = db.trajet(trajetId) ?: return
        AlertDialog.Builder(this)
            .setTitle("Confirmer la réservation")
            .setMessage("$places place(s) pour ${t.depart} → ${t.arrivee}\nle ${t.date} à ${t.heure}\nTotal : ${formaterPrix(t.prix * places)}")
            .setPositiveButton("Réserver") { _, _ ->
                val id = db.reserver(trajetId, Session.nom, places)
                if (id == -1L) {
                    Toast.makeText(this, "Plus assez de places disponibles", Toast.LENGTH_LONG).show()
                } else {
                    notifier(t, places)
                    AlertDialog.Builder(this)
                        .setTitle("Réservation n°$id confirmée")
                        .setMessage("Bon voyage ! Le conducteur ${t.conducteur} vous attend le ${t.date} à ${t.heure}.")
                        .setPositiveButton("Mes réservations") { _, _ ->
                            startActivity(Intent(this, ReservationsActivity::class.java))
                            finish()
                        }
                        .setNegativeButton("Fermer", null)
                        .show()
                    places = 1
                    afficher()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun notifier(t: Trajet, nb: Int) {
        val canal = "reservations"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(canal, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val notif = NotificationCompat.Builder(this, canal)
            .setSmallIcon(R.drawable.ic_car)
            .setContentTitle("Réservation confirmée")
            .setContentText("$nb place(s) ${t.depart} → ${t.arrivee}, le ${t.date} à ${t.heure}")
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(t.id, notif)
        } catch (e: SecurityException) {
            // Permission de notification refusée : la réservation reste valide
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
