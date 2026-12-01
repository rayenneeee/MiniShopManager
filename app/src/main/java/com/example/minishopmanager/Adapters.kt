package com.example.minishopmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adaptateur du catalogue : une carte par produit (grille).
 */
class ProductAdapter(
    private var produits: List<Produit>,
    private val onClick: (Produit) -> Unit,
    private val onAddToCart: (Produit) -> Unit
) : RecyclerView.Adapter<ProductAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val image: ImageView = v.findViewById(R.id.ivProduct)
        val nom: TextView = v.findViewById(R.id.tvName)
        val description: TextView = v.findViewById(R.id.tvDescription)
        val source: TextView = v.findViewById(R.id.tvSource)
        val prix: TextView = v.findViewById(R.id.tvPrice)
        val btnAjouter: View = v.findViewById(R.id.btnAddCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_product_card, parent, false))

    override fun getItemCount(): Int = produits.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = produits[position]
        PhotoLoader.charger(holder.image, p.photoSource, p.imageRes)
        holder.nom.text = p.nom
        holder.description.text = p.description.ifEmpty { "Nouveau produit" }
        holder.source.text = if (p.source == "JSON") "JSON" else "NOUVEAU"
        holder.prix.text = p.prixFormate()
        holder.itemView.setOnClickListener { onClick(p) }
        holder.btnAjouter.setOnClickListener { onAddToCart(p) }
    }

    fun mettreAJour(liste: List<Produit>) {
        produits = liste
        notifyDataSetChanged()
    }
}

/**
 * Adaptateur du panier : quantité modifiable avec + / −.
 */
class CartAdapter(
    private val onChange: () -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val image: ImageView = v.findViewById(R.id.ivCartProduct)
        val nom: TextView = v.findViewById(R.id.tvCartName)
        val totalLigne: TextView = v.findViewById(R.id.tvCartLineTotal)
        val quantite: TextView = v.findViewById(R.id.tvCartQty)
        val btnMoins: View = v.findViewById(R.id.btnCartMinus)
        val btnPlus: View = v.findViewById(R.id.btnCartPlus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false))

    override fun getItemCount(): Int = CartManager.lignes.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val ligne = CartManager.lignes[position]
        PhotoLoader.charger(holder.image, ligne.produit.photoSource, ligne.produit.imageRes)
        holder.nom.text = ligne.produit.nom
        holder.totalLigne.text =
            "${ligne.quantite} × ${ligne.produit.prixFormate()} = ${formaterPrix(ligne.total)}"
        holder.quantite.text = ligne.quantite.toString()
        holder.btnMoins.setOnClickListener {
            CartManager.modifier(holder.bindingAdapterPosition, -1)
            notifyDataSetChanged()
            onChange()
        }
        holder.btnPlus.setOnClickListener {
            CartManager.modifier(holder.bindingAdapterPosition, +1)
            notifyDataSetChanged()
            onChange()
        }
    }
}

/**
 * Adaptateur de l'historique des commandes.
 */
class OrderAdapter(private val commandes: List<Commande>) :
    RecyclerView.Adapter<OrderAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val numero: TextView = v.findViewById(R.id.tvOrderId)
        val total: TextView = v.findViewById(R.id.tvOrderTotal)
        val date: TextView = v.findViewById(R.id.tvOrderDate)
        val details: TextView = v.findViewById(R.id.tvOrderDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false))

    override fun getItemCount(): Int = commandes.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = commandes[position]
        holder.numero.text = "Commande n°${c.id}"
        holder.total.text = formaterPrix(c.total)
        holder.date.text = "${c.date} · ${c.nbArticles} article(s)"
        holder.details.text = c.details
    }
}
