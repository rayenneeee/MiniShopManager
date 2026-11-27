package com.example.minishopmanager

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Détail d'un produit, reçu via les extras de l'Intent.
 */
class ProductDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        title = getString(R.string.detail_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val nom = intent.getStringExtra("nom") ?: "Produit"
        val prix = intent.getDoubleExtra("prix", 0.0)
        val description = intent.getStringExtra("description").orEmpty()
        val source = intent.getStringExtra("source") ?: ""

        findViewById<TextView>(R.id.tvDetailName).text = nom
        findViewById<TextView>(R.id.tvDetailPrice).text = "%.2f DT".format(prix)
        findViewById<TextView>(R.id.tvDetailDescription).text =
            if (description.isNotEmpty()) "$description\n\nSource : $source" else "Source : $source"

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
