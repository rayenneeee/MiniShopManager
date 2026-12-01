package com.example.covoiturage

import android.content.Context
import org.json.JSONObject

/** Un trajet proposé par un conducteur. */
data class Trajet(
    val id: Int = 0,
    val depart: String,
    val arrivee: String,
    val date: String,
    val heure: String,
    val places: Int,
    val prix: Double,
    val conducteur: String,
    val telephone: String
)

/** Une réservation faite par un passager (jointure avec son trajet). */
data class Reservation(
    val id: Int,
    val trajet: Trajet,
    val passager: String,
    val places: Int
) {
    val total: Double get() = trajet.prix * places
}

/** Utilisateur connecté (mémoire) ; persistance via SharedPreferences dans LoginActivity. */
object Session {
    var nom: String = ""
    var telephone: String = ""
    var role: String = "Passager"
}

/** 15 -> "15 DT", 12.5 -> "12.50 DT" */
fun formaterPrix(montant: Double): String =
    if (montant % 1.0 == 0.0) "${montant.toInt()} DT" else "%.2f DT".format(montant)

/** Lit la liste des villes depuis assets/villes.json */
fun lireVilles(context: Context): List<String> = try {
    val json = context.assets.open("villes.json").bufferedReader().use { it.readText() }
    val tab = JSONObject(json).getJSONArray("villes")
    (0 until tab.length()).map { tab.getString(it) }
} catch (e: Exception) {
    listOf("Tunis", "Sousse", "Sfax")
}

/**
 * Photo d'une ville : image principale de son article Wikipédia (chargée par PhotoLoader).
 * Fonctionne aussi pour les villes des trajets publiés par les utilisateurs.
 */
fun photoVille(ville: String): String = "wiki:$ville"
