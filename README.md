# Mini-Shop Manager — SAÉ Conception et Déploiement d'une Solution Mobile

Application mobile de gestion de catalogue et de promotions pour un petit commerce.
**Étudiant :** Rayen SAIDANI — GTIC L3, Groupe 1 — Module Développement mobile (Mme Asma AYARI)

Deux versions : **Android natif (Kotlin + XML)** à la racine du dépôt, et **Flutter (Dart)** dans `flutter_app/`.

## Structure du dépôt

```
minishopmanager/
├── app/src/main/
│   ├── java/com/example/minishopmanager/
│   │   ├── LoginActivity.kt          Login + Remember Me (SharedPreferences)
│   │   ├── ProfileActivity.kt        Bienvenue, Intents implicites, promo, déconnexion
│   │   ├── CatalogActivity.kt        ListView + SimpleAdapter, JSON + SQLite
│   │   ├── AddProductActivity.kt     Ajout de produit dans SQLite
│   │   ├── ProductDetailActivity.kt  Détail via les extras de l'Intent
│   │   ├── LifeCycleActivity.kt      Démo du cycle de vie (Logcat, tag LIFECYCLE)
│   │   ├── DBHelper.kt               SQLiteOpenHelper, table produits
│   │   ├── NotificationHelper.kt     Notification locale promo
│   │   └── Produit.kt                Modèle de données
│   ├── res/layout/                   header, login, profile, catalog, item_product, ...
│   └── assets/produits.json          Catalogue initial
└── flutter_app/                      Version Flutter
```

## Fonctionnalités

| Fonctionnalité | Android (Kotlin) | Flutter (Dart) |
| --- | --- | --- |
| Login + « Se souvenir de moi » | SharedPreferences | shared_preferences |
| Profil « Bienvenue [username] » | Intent explicite + putExtra | Navigator + paramètre |
| Site web / SMS | Intents implicites | — |
| Catalogue | ListView + SimpleAdapter | ListView.separated |
| Catalogue initial | assets/produits.json | assets/produits.json |
| Ajout de produit | SQLite (DBHelper) | Boîte de dialogue |
| Promo | Notification locale | SnackBar |
| Cycle de vie | LifeCycleActivity + Logcat | — |

## Lancer la version Android

1. Android Studio → **File > Open** → dossier racine du dépôt.
2. Attendre la synchronisation Gradle.
3. Démarrer un émulateur (**Device Manager**) puis **Run ▶**.

## Lancer la version Flutter

```bash
cd flutter_app
flutter create .
flutter pub get
flutter run
```

## Captures d'écran (émulateur Pixel 7a, API 34)

| Login | Profil | Catalogue |
| --- | --- | --- |
| <img src="docs/captures/01_login.jpg" width="220"> | <img src="docs/captures/02_profil.jpg" width="220"> | <img src="docs/captures/03_catalogue.jpg" width="220"> |

| Ajout de produit | Catalogue + SQLite | Détail produit |
| --- | --- | --- |
| <img src="docs/captures/04_ajout_produit.jpg" width="220"> | <img src="docs/captures/05_catalogue_sqlite.jpg" width="220"> | <img src="docs/captures/06_detail.jpg" width="220"> |

| Permission notification | Promo envoyée | Cycle de vie |
| --- | --- | --- |
| <img src="docs/captures/07_permission_notif.jpg" width="220"> | <img src="docs/captures/08_promo_envoyee.jpg" width="220"> | <img src="docs/captures/09_cycle_de_vie.jpg" width="220"> |

## Portfolio

Le portfolio complet de la SAÉ est disponible ici : [docs/Portfolio_SAE_MiniShopManager_Rayen_SAIDANI.pdf](docs/Portfolio_SAE_MiniShopManager_Rayen_SAIDANI.pdf)
