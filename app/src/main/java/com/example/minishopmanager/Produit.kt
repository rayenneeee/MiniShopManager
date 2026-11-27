package com.example.minishopmanager

/**
 * Modèle de données d'un produit du catalogue.
 * source = "JSON" (catalogue initial) ou "SQLite" (ajouté par l'utilisateur).
 */
data class Produit(
    val id: Int = 0,
    val nom: String,
    val prix: Double,
    val description: String = "",
    val source: String = "SQLite"
)
