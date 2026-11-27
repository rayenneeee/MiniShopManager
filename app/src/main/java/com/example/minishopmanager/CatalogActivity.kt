package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

/**
 * Catalogue : produits chargés depuis le JSON local (assets) + produits
 * ajoutés par l'utilisateur (SQLite), affichés dans une ListView via un SimpleAdapter.
 */
class CatalogActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var tvCount: TextView
    private lateinit var dbHelper: DBHelper
    private var produits: List<Produit> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)
        title = getString(R.string.catalog_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        listView = findViewById(R.id.listViewProducts)
        tvCount = findViewById(R.id.tvCount)
        dbHelper = DBHelper(this)

        // Clic sur un produit : Toast + ouverture du détail
        listView.setOnItemClickListener { _, _, position, _ ->
            val p = produits[position]
            Toast.makeText(this, "${p.nom} - ${formaterPrix(p.prix)}", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("nom", p.nom)
                putExtra("prix", p.prix)
                putExtra("description", p.description)
                putExtra("source", p.source)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }
    }

    // onResume est appelé à chaque retour sur l'écran : la liste est toujours à jour
    override fun onResume() {
        super.onResume()
        afficherProduits()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun afficherProduits() {
        produits = dbHelper.lister() + chargerProduitsJson()

        // Données pour le SimpleAdapter : une HashMap par ligne
        val donnees = ArrayList<HashMap<String, String>>()
        for (p in produits) {
            donnees.add(
                hashMapOf(
                    "name" to p.nom,
                    "price" to formaterPrix(p.prix),
                    "source" to if (p.source == "JSON") "Catalogue initial (JSON)" else "Ajouté (SQLite)"
                )
            )
        }

        val adapter = SimpleAdapter(
            this,
            donnees,
            R.layout.item_product,
            arrayOf("name", "price", "source"),
            intArrayOf(R.id.tvName, R.id.tvPrice, R.id.tvSource)
        )
        listView.adapter = adapter
        tvCount.text = "${produits.size} produits"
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
                    source = "JSON"
                )
            }
        } catch (e: Exception) {
            Log.e("CATALOG", "Erreur de lecture JSON", e)
            emptyList()
        }
    }

    private fun formaterPrix(prix: Double): String =
        if (prix % 1.0 == 0.0) "${prix.toInt()} DT" else "%.2f DT".format(prix)
}
