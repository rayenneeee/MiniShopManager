import 'package:shared_preferences/shared_preferences.dart';

/// Persistance du login (pattern "Remember Me") avec shared_preferences.
class PrefsService {
  static const _keyUsername = 'username';
  static const _keyRemember = 'remember';

  static Future<void> sauvegarder(String username, bool remember) async {
    final prefs = await SharedPreferences.getInstance();
    if (remember) {
      await prefs.setString(_keyUsername, username);
      await prefs.setBool(_keyRemember, true);
    } else {
      await prefs.clear();
    }
  }

  static Future<(String, bool)> restaurer() async {
    final prefs = await SharedPreferences.getInstance();
    return (
      prefs.getString(_keyUsername) ?? '',
      prefs.getBool(_keyRemember) ?? false,
    );
  }

  static Future<void> deconnecter() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
  }
}
