package com.example.minishopmanager

/**
 * Modèle de données d'un produit du catalogue.
 * source = "JSON" (catalogue initial) ou "SQLite" (ajouté par l'utilisateur).
 * image = clé de l'illustration (phone, headset, watch, keyboard, mouse, box).
 * photo = URL de la photo réelle (Wikimedia Commons) ; vide = recherche Wikipédia par nom.
 */
data class Produit(
    val id: Int = 0,
    val nom: String,
    val prix: Double,
    val description: String = "",
    val source: String = "SQLite",
    val image: String = "box",
    val photo: String = ""
) {
    /** Source de la photo : URL du JSON, sinon photo de l'article Wikipédia du même nom. */
    val photoSource: String
        get() = photo.ifBlank { "wiki:$nom" }

    /** Illustration (vector drawable) associée au produit. */
    val imageRes: Int
        get() = when (image) {
            "phone" -> R.drawable.ic_p_phone
            "headset" -> R.drawable.ic_p_headset
            "watch" -> R.drawable.ic_p_watch
            "keyboard" -> R.drawable.ic_p_keyboard
            "mouse" -> R.drawable.ic_p_mouse
            else -> R.drawable.ic_p_box
        }

    fun prixFormate(): String = formaterPrix(prix)
}

/** Formate un montant en dinars : 1200 -> "1200 DT", 12.5 -> "12.50 DT". */
fun formaterPrix(montant: Double): String =
    if (montant % 1.0 == 0.0) "${montant.toInt()} DT" else "%.2f DT".format(montant)
