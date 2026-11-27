import 'package:flutter/material.dart';

import 'screens/login_screen.dart';

void main() {
  runApp(const MiniShopApp());
}

/// Widget racine de l'application.
class MiniShopApp extends StatelessWidget {
  const MiniShopApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'MiniShop Manager',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorSchemeSeed: const Color(0xFF1565C0),
        useMaterial3: true,
      ),
      home: const LoginScreen(),
    );
  }
}
