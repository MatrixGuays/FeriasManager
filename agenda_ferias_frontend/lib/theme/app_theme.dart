// Importa las herramientas básicas de Flutter para crear temas.
import 'package:flutter/material.dart';

// Esta clase contiene todos los colores y el tema oscuro de la app.
class AppTheme {
  // Colores de fondo y superficie (grises oscuros)
  static const Color background = Color(0xFF1E1E1E);   // Fondo principal casi negro
  static const Color surface = Color(0xFF2D2D2D);      // Fondo de paneles laterales un poco más claro

  // Colores de acento (los que resaltan)
  static const Color primary = Color(0xFFBB86FC);       // Púrpura claro (para títulos, botones)
  static const Color secondary = Color(0xFF03DAC6);     // Verde agua (para detalles)

  // Colores de estado (semánticos, según el manual)
  static const Color verde = Color(0xFF4CAF50);         // Disponible, correcto
  static const Color rojo = Color(0xFFE57373);          // Ocupado, error
  static const Color azul = Color(0xFF64B5F6);          // Información, advertencia
  static const Color gris = Color(0xFF9E9E9E);          // Inactivo, sin datos
  static const Color error = Color(0xFFCF6679);         // Color para errores (rojo suave)

  // Definición completa del tema oscuro que usa la app
  static ThemeData darkTheme = ThemeData.dark().copyWith(
    scaffoldBackgroundColor: background,                 // Fondo general de las pantallas
    primaryColor: primary,                                // Color principal
    colorScheme: const ColorScheme.dark(
      primary: primary,
      secondary: secondary,
      error: error,
      surface: surface,
    ),
    appBarTheme: const AppBarTheme(
      backgroundColor: surface,                           // Barras superiores con color superficie
      elevation: 0,                                       // Sin sombra
    ),
    textTheme: const TextTheme(
      bodyMedium: TextStyle(color: Colors.white70),      // Texto normal en blanco suave
    ),
  );
}