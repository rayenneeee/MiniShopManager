package com.example.covoiturage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Adaptateur de la liste des trajets. */
class TripAdapter(
    private var trajets: List<Trajet>,
    private val onClick: (Trajet) -> Unit
) : RecyclerView.Adapter<TripAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val heure: TextView = v.findViewById(R.id.tvTime)
        val date: TextView = v.findViewById(R.id.tvDate)
        val depart: TextView = v.findViewById(R.id.tvFrom)
        val arrivee: TextView = v.findViewById(R.id.tvTo)
        val prix: TextView = v.findViewById(R.id.tvPrice)
        val conducteur: TextView = v.findViewById(R.id.tvDriver)
        val places: TextView = v.findViewById(R.id.tvSeats)
        val photo: ImageView = v.findViewById(R.id.ivCity)
        val ville: TextView = v.findViewById(R.id.tvCityLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_trip, parent, false))

    override fun getItemCount() = trajets.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val t = trajets[position]
        PhotoLoader.charger(h.photo, photoVille(t.arrivee), R.drawable.ic_car)
        h.ville.text = t.arrivee
        h.heure.text = t.heure
        h.date.text = t.date
        h.depart.text = t.depart
        h.arrivee.text = t.arrivee
        h.prix.text = formaterPrix(t.prix)
        h.conducteur.text = t.conducteur
        h.places.text = if (t.places == 0) "Complet" else "${t.places} place${if (t.places > 1) "s" else ""}"
        h.itemView.alpha = if (t.places == 0) 0.5f else 1f
        h.itemView.setOnClickListener { onClick(t) }
    }

    fun mettreAJour(liste: List<Trajet>) {
        trajets = liste
        notifyDataSetChanged()
    }
}

/** Adaptateur de la liste des réservations. */
class ReservationAdapter(
    private var reservations: List<Reservation>,
    private val onCancel: (Reservation) -> Unit
) : RecyclerView.Adapter<ReservationAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val trajet: TextView = v.findViewById(R.id.tvResRoute)
        val total: TextView = v.findViewById(R.id.tvResTotal)
        val quand: TextView = v.findViewById(R.id.tvResWhen)
        val conducteur: TextView = v.findViewById(R.id.tvResDriver)
        val annuler: View = v.findViewById(R.id.btnCancel)
        val photo: ImageView = v.findViewById(R.id.ivResCity)
        val ville: TextView = v.findViewById(R.id.tvResCityLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_reservation, parent, false))

    override fun getItemCount() = reservations.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val r = reservations[position]
        PhotoLoader.charger(h.photo, photoVille(r.trajet.arrivee), R.drawable.ic_car)
        h.ville.text = r.trajet.arrivee
        h.trajet.text = "${r.trajet.depart} → ${r.trajet.arrivee}"
        h.total.text = formaterPrix(r.total)
        h.quand.text = "${r.trajet.date} à ${r.trajet.heure} · ${r.places} place(s)"
        h.conducteur.text = "Conducteur : ${r.trajet.conducteur} (${r.trajet.telephone})"
        h.annuler.setOnClickListener { onCancel(r) }
    }

    fun mettreAJour(liste: List<Reservation>) {
        reservations = liste
        notifyDataSetChanged()
    }
}
