// Archivo: lib/theme/app_theme.dart
import 'package:flutter/material.dart';

class AppTheme {
  // Colores apagados, alto contraste (modo oscuro)
  static const Color background = Color(0xFF1E1E1E);
  static const Color surface = Color(0xFF2D2D2D);
  static const Color primary = Color(0xFFBB86FC);
  static const Color secondary = Color(0xFF03DAC6);
  static const Color error = Color(0xFFCF6679);
  
  // Colores semánticos
  static const Color verde = Color(0xFF4CAF50);   // disponible / correcto
  static const Color rojo = Color(0xFFE57373);    // ocupado / lleno / error
  static const Color azul = Color(0xFF64B5F6);    // información / advertencia
  static const Color gris = Color(0xFF9E9E9E);    // inactivo / deshabilitado

  static ThemeData darkTheme = ThemeData.dark().copyWith(
    scaffoldBackgroundColor: background,
    primaryColor: primary,
    colorScheme: ColorScheme.dark(
      primary: primary,
      secondary: secondary,
      error: error,
      surface: surface,
    ),
    appBarTheme: AppBarTheme(
      backgroundColor: surface,
      elevation: 0,
    ),
    // Tipografía clara
    textTheme: TextTheme(
      bodyMedium: TextStyle(color: Colors.white70),
    ),
  );
}