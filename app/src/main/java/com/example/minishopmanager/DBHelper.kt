package com.example.minishopmanager

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Une commande enregistrée. */
data class Commande(
    val id: Int,
    val date: String,
    val nbArticles: Int,
    val total: Double,
    val details: String
)

/**
 * Base de données locale SQLite "minishop.db" :
 *  - table produits  : produits ajoutés par l'utilisateur
 *  - table commandes : commandes passées depuis le panier (version 2)
 */
class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "minishop.db"
        const val DB_VERSION = 2
        const val TABLE = "produits"
        const val TABLE_COMMANDES = "commandes"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prix REAL NOT NULL CHECK(prix >= 0),
                description TEXT
            )
            """.trimIndent()
        )
        creerTableCommandes(db)
    }

    // Passage de la version 1 à 2 : on ajoute la table commandes sans perdre les produits
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) creerTableCommandes(db)
    }

    private fun creerTableCommandes(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_COMMANDES(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                nb_articles INTEGER NOT NULL,
                total REAL NOT NULL,
                details TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    // ---------- Produits ----------

    fun ajouter(p: Produit): Long {
        val values = ContentValues().apply {
            put("nom", p.nom)
            put("prix", p.prix)
            put("description", p.description)
        }
        return writableDatabase.insert(TABLE, null, values)
    }

    fun lister(): List<Produit> {
        val liste = mutableListOf<Produit>()
        readableDatabase.rawQuery(
            "SELECT id, nom, prix, description FROM $TABLE ORDER BY id DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(
                    Produit(
                        id = c.getInt(0),
                        nom = c.getString(1),
                        prix = c.getDouble(2),
                        description = c.getString(3) ?: "",
                        source = "SQLite"
                    )
                )
            }
        }
        return liste
    }

    fun supprimer(id: Int): Int =
        writableDatabase.delete(TABLE, "id = ?", arrayOf(id.toString()))

    // ---------- Commandes ----------

    /** Enregistre le contenu du panier comme une commande et retourne son numéro. */
    fun enregistrerCommande(lignes: List<LignePanier>): Long {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date())
        val details = lignes.joinToString(", ") { "${it.quantite} × ${it.produit.nom}" }
        val values = ContentValues().apply {
            put("date", date)
            put("nb_articles", lignes.sumOf { it.quantite })
            put("total", lignes.sumOf { it.total })
            put("details", details)
        }
        return writableDatabase.insert(TABLE_COMMANDES, null, values)
    }

    fun listerCommandes(): List<Commande> {
        val liste = mutableListOf<Commande>()
        readableDatabase.rawQuery(
            "SELECT id, date, nb_articles, total, details FROM $TABLE_COMMANDES ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(
                    Commande(
                        id = c.getInt(0),
                        date = c.getString(1),
                        nbArticles = c.getInt(2),
                        total = c.getDouble(3),
                        details = c.getString(4)
                    )
                )
            }
        }
        return liste
    }
}
