// lib/widgets/layout/side_menu.dart
// Menú lateral fijo con opciones y resaltado de la opción seleccionada.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../theme/app_theme.dart';

class MenuState extends ChangeNotifier {
  int _selectedIndex = 0;
  int get selectedIndex => _selectedIndex;

  void selectIndex(int index) {
    _selectedIndex = index;
    notifyListeners();
  }
}

class SideMenu extends StatelessWidget {
  final List<MenuItem> menuItems = const [
    MenuItem('Calendario', Icons.calendar_month),
    MenuItem('Ferias', Icons.storefront),
    MenuItem('Feriantes', Icons.people),
    MenuItem('Finanzas', Icons.attach_money),
    MenuItem('Archivo', Icons.archive),
  ];

  const SideMenu({super.key});

  @override
  Widget build(BuildContext context) {
    return Consumer<MenuState>(
      builder: (context, menuState, _) {
        return Container(
          width: 200,
          color: AppTheme.surface,
          child: Column(
            children: [
              const Padding(
                padding: EdgeInsets.all(16.0),
                child: Text(
                  'Agenda Ferias',
                  style: TextStyle(
                    color: AppTheme.primary,
                    fontSize: 20,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              const Divider(color: Colors.white24),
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
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(30),
                  ),
                  selectedTileColor: AppTheme.primary.withOpacity(0.3),
                  onTap: () {
                    menuState.selectIndex(idx);
                  },
                );
              }).toList(),
            ],
          ),
        );
      },
    );
  }
}

class MenuItem {
  final String title;
  final IconData icon;
  const MenuItem(this.title, this.icon);
}