// lib/providers/advertencias_provider.dart
// Proveedor global para recordar qué fechas tienen advertencias de rubro duplicado ya aceptadas.
// Así, aunque el backend las siga enviando, el frontend no las mostrará en la misma sesión.

import 'package:flutter/material.dart';

class AdvertenciasProvider extends ChangeNotifier {
  // Conjunto de fechas (solo día, mes, año) para las que se ha aceptado la advertencia.
  final Set<DateTime> _aceptadas = {};

  // Verifica si una fecha ya fue aceptada.
  bool fueAceptada(DateTime fecha) {
    // Normalizamos la fecha para comparar solo día, mes y año.
    final normalized = DateTime(fecha.year, fecha.month, fecha.day);
    return _aceptadas.contains(normalized);
  }

  // Marca una fecha como aceptada.
  void aceptar(DateTime fecha) {
    final normalized = DateTime(fecha.year, fecha.month, fecha.day);
    _aceptadas.add(normalized);
    notifyListeners(); // Notifica a los widgets que escuchan.
  }

  // Opcional: para depuración o para limpiar.
  void limpiar() {
    _aceptadas.clear();
    notifyListeners();
  }
}