package com.example.minishopmanager

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Écran Profil : message de bienvenue, navigation, Intents implicites,
 * notification promo et déconnexion.
 */
class ProfileActivity : AppCompatActivity() {

    private val REQUEST_NOTIF = 42
    private val messagePromo = "-20 % sur les casques Bluetooth aujourd'hui !"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Récupération du username transmis par l'Intent explicite
        val username = intent.getStringExtra(LoginActivity.EXTRA_USERNAME) ?: "Utilisateur"
        findViewById<TextView>(R.id.tvWelcome).text = "Bienvenue $username"
        findViewById<TextView>(R.id.tvAvatar).text = username.take(1).uppercase()

        // Navigation vers le catalogue (Intent explicite)
        findViewById<Button>(R.id.btnCatalog).setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }

        // Historique des commandes (SQLite)
        findViewById<Button>(R.id.btnOrders).setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
        }

        // Notification promo
        findViewById<Button>(R.id.btnPromo).setOnClickListener { envoyerPromo() }

        // Intent implicite : ouvrir le site web
        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        }

        // Intent implicite : SMS pré-rempli
        findViewById<Button>(R.id.btnSms).setOnClickListener {
            val sms = Intent(Intent.ACTION_VIEW, Uri.parse("sms:123456789"))
            sms.putExtra("sms_body", "Mini-Shop : $messagePromo")
            startActivity(sms)
        }

        // Démo du cycle de vie
        findViewById<Button>(R.id.btnLifecycle).setOnClickListener {
            startActivity(Intent(this, LifeCycleActivity::class.java))
        }

        // Déconnexion : effacement des préférences et retour au Login
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                .edit().clear().apply()
            Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun envoyerPromo() {
        // Android 13+ : il faut demander la permission à l'utilisateur
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIF
            )
            return
        }
        NotificationHelper.envoyerPromo(this, messagePromo)
        Toast.makeText(this, "Promo envoyée", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIF) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                envoyerPromo()
            } else {
                Toast.makeText(this, "Permission de notification refusée", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
