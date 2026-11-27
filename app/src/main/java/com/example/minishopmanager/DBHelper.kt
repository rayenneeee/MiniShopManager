package com.example.minishopmanager

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base de données locale SQLite "minishop.db" (table produits).
 */
class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "minishop.db"
        const val DB_VERSION = 1
        const val TABLE = "produits"
    }

    // Appelée une seule fois, au premier lancement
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
    }

    // Appelée quand DB_VERSION augmente
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    /** Insère un produit et retourne son id (-1 en cas d'erreur). */
    fun ajouter(p: Produit): Long {
        val values = ContentValues().apply {
            put("nom", p.nom)
            put("prix", p.prix)
            put("description", p.description)
        }
        return writableDatabase.insert(TABLE, null, values)
    }

    /** Retourne tous les produits enregistrés, du plus récent au plus ancien. */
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

    /** Supprime un produit par son id. */
    fun supprimer(id: Int): Int =
        writableDatabase.delete(TABLE, "id = ?", arrayOf(id.toString()))
}
