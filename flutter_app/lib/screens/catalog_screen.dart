import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart' show rootBundle;

import '../models/produit.dart';

/// Catalogue chargé depuis assets/produits.json, affiché avec ListView.builder.
class CatalogScreen extends StatefulWidget {
  const CatalogScreen({super.key});

  @override
  State<CatalogScreen> createState() => _CatalogScreenState();
}

class _CatalogScreenState extends State<CatalogScreen> {
  List<Produit> _produits = [];
  bool _chargement = true;

  @override
  void initState() {
    super.initState();
    _chargerProduits();
  }

  Future<void> _chargerProduits() async {
    final json = await rootBundle.loadString('assets/produits.json');
    final liste = (jsonDecode(json)['produits'] as List)
        .map((e) => Produit.fromJson(e as Map<String, dynamic>))
        .toList();
    setState(() {
      _produits = liste;
      _chargement = false;
    });
  }

  Future<void> _ajouterProduit() async {
    final nomCtrl = TextEditingController();
    final prixCtrl = TextEditingController();
    final produit = await showDialog<Produit>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Nouveau produit'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: nomCtrl,
              decoration: const InputDecoration(labelText: 'Nom du produit'),
            ),
            TextField(
              controller: prixCtrl,
              keyboardType: const TextInputType.numberWithOptions(decimal: true),
              decoration: const InputDecoration(labelText: 'Prix (DT)'),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Annuler'),
          ),
          FilledButton(
            onPressed: () {
              final prix = double.tryParse(prixCtrl.text.replaceAll(',', '.'));
              if (nomCtrl.text.trim().isEmpty || prix == null || prix < 0) return;
              Navigator.pop(ctx, Produit(nom: nomCtrl.text.trim(), prix: prix));
            },
            child: const Text('Ajouter'),
          ),
        ],
      ),
    );
    if (produit != null) {
      setState(() => _produits.insert(0, produit));
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Catalogue (${_produits.length})')),
      floatingActionButton: FloatingActionButton(
        onPressed: _ajouterProduit,
        child: const Icon(Icons.add),
      ),
      body: _chargement
          ? const Center(child: CircularProgressIndicator())
          : ListView.separated(
              itemCount: _produits.length,
              separatorBuilder: (_, __) => const Divider(height: 1),
              itemBuilder: (context, i) {
                final p = _produits[i];
                return ListTile(
                  leading: const Icon(Icons.shopping_bag),
                  title: Text(p.nom),
                  subtitle: p.description.isEmpty ? null : Text(p.description),
                  trailing: Text(
                    p.prixFormate,
                    style: const TextStyle(fontWeight: FontWeight.bold),
                  ),
                  onTap: () => ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text('${p.nom} - ${p.prixFormate}')),
                  ),
                );
              },
            ),
    );
  }
}
