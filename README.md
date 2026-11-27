# Mini-Shop Manager — SAÉ Conception et Déploiement d'une Solution Mobile

Application mobile de gestion de catalogue et de promotions pour un petit commerce.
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
