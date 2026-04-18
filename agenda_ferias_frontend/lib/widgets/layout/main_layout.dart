// lib/widgets/layout/main_layout.dart
// Layout principal: menú lateral izquierdo y área de contenido a la derecha.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'side_menu.dart';
import '../../screens/calendario_screen.dart';
import '../../screens/ferias_screen.dart';
import '../../screens/feriantes_screen.dart';
import '../../screens/finanzas_screen.dart';
import '../../screens/archivo_screen.dart';

class MainLayout extends StatelessWidget {
  const MainLayout({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Row(
        children: [
           const SideMenu(),
          Expanded(
            child: Consumer<MenuState>(
              builder: (context, menuState, _) {
                return IndexedStack(
                  index: menuState.selectedIndex,
                  children: const [
                    CalendarioScreen(),
                    FeriasScreen(),
                    FeriantesScreen(),
                    FinanzasScreen(),
                    ArchivoScreen(),
                  ],
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}