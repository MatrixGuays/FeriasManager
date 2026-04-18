// Archivo: lib/widgets/layout/side_menu.dart
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../screens/calendario_screen.dart';
import '../../screens/ferias_screen.dart';
import '../../screens/feriantes_screen.dart';
import '../../screens/finanzas_screen.dart';
import '../../screens/archivo_screen.dart';
import '../../theme/app_theme.dart';

// Proveedor simple para manejar la pantalla activa
class MenuState extends ChangeNotifier {
  int _selectedIndex = 0;
  int get selectedIndex => _selectedIndex;

  void selectIndex(int index) {
    _selectedIndex = index;
    notifyListeners();
  }
}

class SideMenu extends StatelessWidget {
  // Opciones del menú según el manual
  final List<MenuItem> menuItems = const [
    MenuItem('Calendario', Icons.calendar_month),
    MenuItem('Ferias', Icons.storefront),
    MenuItem('Feriantes', Icons.people),
    MenuItem('Finanzas', Icons.attach_money),
    MenuItem('Archivo', Icons.archive),
  ];

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider(
      create: (_) => MenuState(),
      child: Consumer<MenuState>(
        builder: (context, menuState, _) {
          return Container(
            width: 200, // Ancho fijo
            color: AppTheme.surface,
            child: Column(
              children: [
                // Logo o título
                Padding(
                  padding: const EdgeInsets.all(16.0),
                  child: Text(
                    'Agenda Ferias',
                    style: TextStyle(
                      color: AppTheme.primary,
                      fontSize: 20,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
                Divider(color: Colors.white24),
                // Opciones del menú
                ...menuItems.asMap().entries.map((entry) {
                  int idx = entry.key;
                  MenuItem item = entry.value;
                  return ListTile(
                    leading: Icon(
                      item.icon,
                      color: menuState.selectedIndex == idx
                          ? AppTheme.primary
                          : Colors.white70,
                    ),
                    title: Text(
                      item.title,
                      style: TextStyle(
                        color: menuState.selectedIndex == idx
                            ? AppTheme.primary
                            : Colors.white70,
                      ),
                    ),
                    selected: menuState.selectedIndex == idx,
                    onTap: () {
                      menuState.selectIndex(idx);
                      // Navegar a la pantalla correspondiente
                      Widget screen;
                      switch (idx) {
                        case 0:
                          screen = CalendarioScreen();
                          break;
                        case 1:
                          screen = FeriasScreen();
                          break;
                        case 2:
                          screen = FeriantesScreen();
                          break;
                        case 3:
                          screen = FinanzasScreen();
                          break;
                        case 4:
                          screen = ArchivoScreen();
                          break;
                        default:
                          screen = CalendarioScreen();
                      }
                      Navigator.pushReplacement(
                        context,
                        MaterialPageRoute(
                          builder: (context) => MainLayout(child: screen),
                        ),
                      );
                    },
                  );
                }).toList(),
              ],
            ),
          );
        },
      ),
    );
  }
}

class MenuItem {
  final String title;
  final IconData icon;
  const MenuItem(this.title, this.icon);
}