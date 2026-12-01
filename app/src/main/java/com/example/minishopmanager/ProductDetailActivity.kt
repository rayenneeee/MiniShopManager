package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

/**
 * Détail d'un produit (reçu via les extras de l'Intent) avec choix de la quantité
 * et ajout au panier.
 */
class ProductDetailActivity : AppCompatActivity() {

    private var quantite = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        title = getString(R.string.detail_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val produit = Produit(
            nom = intent.getStringExtra("nom") ?: "Produit",
            prix = intent.getDoubleExtra("prix", 0.0),
            description = intent.getStringExtra("description").orEmpty(),
            source = intent.getStringExtra("source") ?: "",
            image = intent.getStringExtra("image") ?: "box",
            photo = intent.getStringExtra("photo").orEmpty()
        )

        PhotoLoader.charger(findViewById(R.id.ivProduct), produit.photoSource, produit.imageRes)
        findViewById<TextView>(R.id.tvDetailName).text = produit.nom
        findViewById<TextView>(R.id.tvDetailPrice).text = produit.prixFormate()
        findViewById<TextView>(R.id.tvDetailDescription).text =
            produit.description.ifEmpty { "Produit ajouté par le gérant." } +
                "\nSource : ${produit.source}"

        val tvQty = findViewById<TextView>(R.id.tvQty)
        findViewById<Button>(R.id.btnMinus).setOnClickListener {
            if (quantite > 1) quantite--
            tvQty.text = quantite.toString()
        }
        findViewById<Button>(R.id.btnPlus).setOnClickListener {
            quantite++
            tvQty.text = quantite.toString()
        }

        findViewById<Button>(R.id.btnAddToCart).setOnClickListener { v ->
            CartManager.ajouter(produit, quantite)
            Snackbar.make(v, "$quantite × ${produit.nom} ajouté au panier", Snackbar.LENGTH_LONG)
                .setAction("Voir le panier") {
                    startActivity(Intent(this, CartActivity::class.java))
                }
                .show()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
