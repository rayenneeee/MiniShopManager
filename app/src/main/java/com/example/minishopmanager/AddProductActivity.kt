package com.example.minishopmanager

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Formulaire d'ajout de produit, enregistré dans SQLite.
 */
class AddProductActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)
        title = getString(R.string.add_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val etName = findViewById<EditText>(R.id.etProductName)
        val etPrice = findViewById<EditText>(R.id.etProductPrice)
        val dbHelper = DBHelper(this)

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val nom = etName.text.toString().trim()
            val prix = etPrice.text.toString().replace(',', '.').toDoubleOrNull()

            // Validation de la saisie avant insertion (cohérence des données)
            when {
                nom.isEmpty() -> etName.error = "Nom obligatoire"
                prix == null || prix < 0 -> etPrice.error = "Prix invalide"
                else -> {
                    val id = dbHelper.ajouter(Produit(nom = nom, prix = prix))
                    if (id != -1L) {
                        Toast.makeText(this, "Produit ajouté", Toast.LENGTH_SHORT).show()
                        finish() // retour au catalogue, qui se recharge dans onResume()
                    } else {
                        Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
