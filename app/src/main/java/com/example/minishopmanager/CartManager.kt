package com.example.minishopmanager

/** Une ligne du panier : un produit et sa quantité. */
data class LignePanier(val produit: Produit, var quantite: Int) {
    val total: Double get() = produit.prix * quantite
}

/**
 * Panier en mémoire, partagé par tous les écrans (singleton).
 */
object CartManager {

    val lignes = mutableListOf<LignePanier>()

    fun ajouter(produit: Produit, quantite: Int = 1) {
        val existante = lignes.find { it.produit.nom == produit.nom }
        if (existante != null) {
            existante.quantite += quantite
        } else {
            lignes.add(LignePanier(produit, quantite))
        }
    }

    /** Ajoute delta (+1 / -1) à la quantité ; supprime la ligne si elle tombe à 0. */
    fun modifier(position: Int, delta: Int) {
        if (position !in lignes.indices) return
        val ligne = lignes[position]
        ligne.quantite += delta
        if (ligne.quantite <= 0) lignes.removeAt(position)
    }

    fun nombreArticles(): Int = lignes.sumOf { it.quantite }

    fun total(): Double = lignes.sumOf { it.total }

    fun vider() = lignes.clear()
}
