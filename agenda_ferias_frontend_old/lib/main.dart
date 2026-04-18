// Archivo: lib/main.dart
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'screens/calendario_screen.dart';
import 'screens/ferias_screen.dart';
import 'screens/feriantes_screen.dart';
import 'screens/finanzas_screen.dart';
import 'screens/archivo_screen.dart';
import 'widgets/layout/main_layout.dart';
import 'theme/app_theme.dart';
import 'services/api_client.dart';

void main() {
  // Inicializar el cliente de API (singleton)
  ApiClient.init('http://localhost:8080');
  runApp(MyApp());
}

class MyApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Agenda Ferias',
      theme: AppTheme.darkTheme, // Modo oscuro según manual
      debugShowCheckedModeBanner: false,
      home: MainLayout(
        child: CalendarioScreen(), // Pantalla inicial: Calendario
      ),
    );
  }
}