package com.example.covoiturage

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import org.json.JSONObject

/**
 * Base SQLite "covoit.db" :
 *  - trajets      : trajets proposés (pré-remplie depuis assets/trajets.json)
 *  - reservations : places réservées par les passagers (clé étrangère vers trajets)
 */
class CovoitDB(private val context: Context) :
    SQLiteOpenHelper(context, "covoit.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE trajets(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                depart TEXT NOT NULL,
                arrivee TEXT NOT NULL,
                date TEXT NOT NULL,
                heure TEXT NOT NULL,
                places INTEGER NOT NULL CHECK(places >= 0),
                prix REAL NOT NULL CHECK(prix >= 0),
                conducteur TEXT NOT NULL,
                telephone TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE reservations(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                trajet_id INTEGER NOT NULL REFERENCES trajets(id),
                passager TEXT NOT NULL,
                places INTEGER NOT NULL CHECK(places > 0)
            )
            """.trimIndent()
        )
        importerTrajetsJson(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS reservations")
        db.execSQL("DROP TABLE IF EXISTS trajets")
        onCreate(db)
    }

    /** Premier lancement : copie des trajets du fichier JSON dans la base. */
    private fun importerTrajetsJson(db: SQLiteDatabase) {
        try {
            val json = context.assets.open("trajets.json").bufferedReader().use { it.readText() }
            val tab = JSONObject(json).getJSONArray("trajets")
            for (i in 0 until tab.length()) {
                val o = tab.getJSONObject(i)
                db.insert("trajets", null, ContentValues().apply {
                    put("depart", o.getString("depart"))
                    put("arrivee", o.getString("arrivee"))
                    put("date", o.getString("date"))
                    put("heure", o.getString("heure"))
                    put("places", o.getInt("places"))
                    put("prix", o.getDouble("prix"))
                    put("conducteur", o.getString("conducteur"))
                    put("telephone", o.getString("telephone"))
                })
            }
        } catch (e: Exception) {
            Log.e("COVOIT", "Import JSON impossible", e)
        }
    }

    private fun lireTrajet(c: Cursor, offset: Int = 0) = Trajet(
        id = c.getInt(offset),
        depart = c.getString(offset + 1),
        arrivee = c.getString(offset + 2),
        date = c.getString(offset + 3),
        heure = c.getString(offset + 4),
        places = c.getInt(offset + 5),
        prix = c.getDouble(offset + 6),
        conducteur = c.getString(offset + 7),
        telephone = c.getString(offset + 8)
    )

    private val colonnes = "t.id, t.depart, t.arrivee, t.date, t.heure, t.places, t.prix, t.conducteur, t.telephone"

    /** Recherche des trajets ; "Toutes" = pas de filtre sur la ville. */
    fun rechercher(depart: String, arrivee: String): List<Trajet> {
        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (depart != TOUTES) { conditions.add("t.depart = ?"); args.add(depart) }
        if (arrivee != TOUTES) { conditions.add("t.arrivee = ?"); args.add(arrivee) }
        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")
        val liste = mutableListOf<Trajet>()
        readableDatabase.rawQuery(
            "SELECT $colonnes FROM trajets t $where ORDER BY t.id", args.toTypedArray()
        ).use { c -> while (c.moveToNext()) liste.add(lireTrajet(c)) }
        return liste
    }

    fun trajet(id: Int): Trajet? =
        readableDatabase.rawQuery("SELECT $colonnes FROM trajets t WHERE t.id = ?", arrayOf(id.toString()))
            .use { c -> if (c.moveToFirst()) lireTrajet(c) else null }

    fun publier(t: Trajet): Long = writableDatabase.insert("trajets", null, ContentValues().apply {
        put("depart", t.depart)
        put("arrivee", t.arrivee)
        put("date", t.date)
        put("heure", t.heure)
        put("places", t.places)
        put("prix", t.prix)
        put("conducteur", t.conducteur)
        put("telephone", t.telephone)
    })

    /**
     * Réserve des places dans une transaction : on vérifie les places restantes,
     * on les décrémente puis on crée la réservation. Retourne l'id ou -1.
     */
    fun reserver(trajetId: Int, passager: String, places: Int): Long {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val restantes = db.rawQuery("SELECT places FROM trajets WHERE id = ?", arrayOf(trajetId.toString()))
                .use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            if (places <= 0 || places > restantes) return -1
            db.execSQL("UPDATE trajets SET places = places - ? WHERE id = ?", arrayOf<Any>(places, trajetId))
            val id = db.insert("reservations", null, ContentValues().apply {
                put("trajet_id", trajetId)
                put("passager", passager)
                put("places", places)
            })
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
        }
    }

    fun reservations(passager: String): List<Reservation> {
        val liste = mutableListOf<Reservation>()
        readableDatabase.rawQuery(
            "SELECT r.id, r.passager, r.places, $colonnes FROM reservations r " +
                "JOIN trajets t ON t.id = r.trajet_id WHERE r.passager = ? ORDER BY r.id DESC",
            arrayOf(passager)
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(Reservation(c.getInt(0), lireTrajet(c, 3), c.getString(1), c.getInt(2)))
            }
        }
        return liste
    }

    /** Annule une réservation et rend les places au trajet. */
    fun annuler(r: Reservation) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("UPDATE trajets SET places = places + ? WHERE id = ?", arrayOf<Any>(r.places, r.trajet.id))
            db.delete("reservations", "id = ?", arrayOf(r.id.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        const val TOUTES = "Toutes les villes"
    }
}
