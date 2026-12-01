package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

/**
 * Catalogue : produits du JSON local (assets) + produits ajoutés (SQLite),
 * affichés en grille de cartes avec un RecyclerView.
 */
class CatalogActivity : AppCompatActivity() {

    private lateinit var tvCount: TextView
    private lateinit var btnCart: Button
    private lateinit var dbHelper: DBHelper
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)
        title = getString(R.string.catalog_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        tvCount = findViewById(R.id.tvCount)
        btnCart = findViewById(R.id.btnCart)
        dbHelper = DBHelper(this)

        adapter = ProductAdapter(
            emptyList(),
            onClick = { p -> ouvrirDetail(p) },
            onAddToCart = { p ->
                CartManager.ajouter(p)
                majBoutonPanier()
                Toast.makeText(this, "${p.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
            }
        )
        val rv = findViewById<RecyclerView>(R.id.rvProducts)
        rv.layoutManager = GridLayoutManager(this, 2)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }
        btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    // Rechargé à chaque retour sur l'écran (après un ajout de produit ou une commande)
    override fun onResume() {
        super.onResume()
        val produits = dbHelper.lister() + chargerProduitsJson()
        adapter.mettreAJour(produits)
        tvCount.text = "${produits.size} produits disponibles"
        majBoutonPanier()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun majBoutonPanier() {
        btnCart.text = "Panier (${CartManager.nombreArticles()})"
    }

    private fun ouvrirDetail(p: Produit) {
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra("nom", p.nom)
            putExtra("prix", p.prix)
            putExtra("description", p.description)
            putExtra("source", p.source)
            putExtra("image", p.image)
            putExtra("photo", p.photo)
        }
        startActivity(intent)
    }

    /** Lecture et parsing de assets/produits.json */
    private fun chargerProduitsJson(): List<Produit> {
        return try {
            val json = assets.open("produits.json").bufferedReader().use { it.readText() }
            val tableau = JSONObject(json).getJSONArray("produits")
            (0 until tableau.length()).map { i ->
                val o = tableau.getJSONObject(i)
                Produit(
                    nom = o.getString("nom"),
                    prix = o.getDouble("prix"),
                    description = o.optString("description", ""),
                    source = "JSON",
                    image = o.optString("image", "box"),
                    photo = o.optString("photo", "")
                )
            }
        } catch (e: Exception) {
            Log.e("CATALOG", "Erreur de lecture JSON", e)
            emptyList()
        }
    }
}
