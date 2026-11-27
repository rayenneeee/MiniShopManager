/// Modèle de données d'un produit.
class Produit {
  final String nom;
  final double prix;
  final String description;

  const Produit({
    required this.nom,
    required this.prix,
    this.description = '',
  });

  factory Produit.fromJson(Map<String, dynamic> json) => Produit(
        nom: json['nom'] as String,
        prix: (json['prix'] as num).toDouble(),
        description: (json['description'] ?? '') as String,
      );

  String get prixFormate =>
      prix % 1 == 0 ? '${prix.toInt()} DT' : '${prix.toStringAsFixed(2)} DT';
}
