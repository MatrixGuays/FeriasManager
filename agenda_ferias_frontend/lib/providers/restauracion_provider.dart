// lib/providers/restauracion_provider.dart
// Proveedor global que notifica cuando se restaura o archiva una feria/feriante.
// Las pantallas que lo necesiten pueden escuchar este contador y recargar datos.

import 'package:flutter/material.dart';

class RestauracionProvider extends ChangeNotifier {
  int _contador = 0;

  int get contador => _contador;

  void notificarCambio() {
    _contador++;
    notifyListeners();
  }
}