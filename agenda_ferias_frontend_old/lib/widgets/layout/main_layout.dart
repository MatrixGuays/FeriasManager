// Archivo: lib/widgets/layout/main_layout.dart
import 'package:flutter/material.dart';
import 'side_menu.dart';

class MainLayout extends StatelessWidget {
  final Widget child; // El contenido de la zona derecha

  const MainLayout({Key? key, required this.child}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Row(
        children: [
          // Menú lateral izquierdo (ancho fijo)
          SideMenu(),
          // Zona derecha: siempre dividida en 30% / 70%
          Expanded(
            child: Row(
              children: [
                // Columna izquierda (30%)
                Container(
                  width: MediaQuery.of(context).size.width * 0.3,
                  color: AppTheme.surface,
                  child: _buildLeftPanel(context),
                ),
                // Columna derecha (70%)
                Container(
                  width: MediaQuery.of(context).size.width * 0.7,
                  color: AppTheme.background,
                  child: child,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  // El contenido del panel izquierdo varía según la pantalla activa.
  // Aquí se puede usar un Provider para saber qué pantalla está activa.
  Widget _buildLeftPanel(BuildContext context) {
    // Por ahora, placeholder
    return Center(
      child: Text(
        'Contexto',
        style: TextStyle(color: Colors.white70),
      ),
    );
  }
}