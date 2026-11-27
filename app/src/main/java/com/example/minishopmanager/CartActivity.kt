package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Panier : modification des quantités, total, puis passage de la commande
 * (enregistrée dans la table SQLite "commandes").
 */
class CartActivity : AppCompatActivity() {

    private lateinit var tvTotal: TextView
    private lateinit var tvItems: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)
        title = getString(R.string.cart_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        tvTotal = findViewById(R.id.tvTotal)
        tvItems = findViewById(R.id.tvItems)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = CartAdapter { majResume() }
        val rv = findViewById<RecyclerView>(R.id.rvCart)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnOrder).setOnClickListener { confirmerCommande() }
        majResume()
    }

    private fun majResume() {
        val nb = CartManager.nombreArticles()
        tvItems.text = "Total ($nb article${if (nb > 1) "s" else ""})"
        tvTotal.text = formaterPrix(CartManager.total())
        tvEmpty.visibility = if (CartManager.lignes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmerCommande() {
        if (CartManager.lignes.isEmpty()) {
            Toast.makeText(this, getString(R.string.cart_empty), Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Confirmer la commande")
            .setMessage(
                "${CartManager.nombreArticles()} article(s) pour un total de " +
                    "${formaterPrix(CartManager.total())}.\nValider la commande ?"
            )
            .setPositiveButton("Commander") { _, _ -> passerCommande() }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun passerCommande() {
        val total = CartManager.total()
        val numero = DBHelper(this).enregistrerCommande(CartManager.lignes.toList())
        if (numero == -1L) {
            Toast.makeText(this, "Erreur lors de la commande", Toast.LENGTH_SHORT).show()
            return
        }
        CartManager.vider()
        adapter.notifyDataSetChanged()
        majResume()

        AlertDialog.Builder(this)
            .setTitle("Commande n°$numero confirmée")
            .setMessage("Merci ! Montant : ${formaterPrix(total)}")
            .setPositiveButton("Voir mes commandes") { _, _ ->
                startActivity(Intent(this, OrdersActivity::class.java))
                finish()
            }
            .setNegativeButton("Fermer", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
