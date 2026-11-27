package com.example.minishopmanager

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Démo du cycle de vie : chaque méthode affiche son état et l'écrit dans Logcat
 * (filtrer Logcat sur le tag "LIFECYCLE").
 */
class LifeCycleActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvHistory: TextView
    private val historique = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lifecycle)
        title = "Cycle de vie"
        tvStatus = findViewById(R.id.tvStatus)
        tvHistory = findViewById(R.id.tvHistory)
        etat("onCreate")
    }

    override fun onStart() { super.onStart(); etat("onStart") }
    override fun onResume() { super.onResume(); etat("onResume") }
    override fun onPause() { super.onPause(); etat("onPause") }
    override fun onStop() { super.onStop(); etat("onStop") }
    override fun onRestart() { super.onRestart(); etat("onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.d("LIFECYCLE", "onDestroy appelé") }

    private fun etat(nom: String) {
        Log.d("LIFECYCLE", "$nom appelé")
        historique.add(nom)
        tvStatus.text = "État : $nom"
        tvHistory.text = historique.joinToString(" → ")
    }
}
