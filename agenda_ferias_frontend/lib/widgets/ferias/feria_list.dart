// lib/widgets/ferias/feria_list.dart
// Lista de ferias con selección.
import 'package:flutter/material.dart';
import '../../models/feria.dart';
import '../../theme/app_theme.dart';

class FeriaList extends StatelessWidget {
  final List<Feria> ferias;
  final int? selectedFeriaId;
  final Function(Feria) onFeriaSelected;
  final VoidCallback onNuevaFeria;

  const FeriaList({
    Key? key,
    required this.ferias,
    this.selectedFeriaId,
    required this.onFeriaSelected,
    required this.onNuevaFeria,
  }) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.all(16.0),
          child: ElevatedButton(onPressed: onNuevaFeria, child: const Text('Nueva feria')),
        ),
        Expanded(
          child: ferias.isEmpty
              ? const Center(child: Text('No hay ferias'))
              : ListView.builder(
                  itemCount: ferias.length,
                  itemBuilder: (context, index) {
                    final feria = ferias[index];
                    final isSelected = feria.id == selectedFeriaId;
                    return ListTile(
                      title: Text(
                        feria.nombre,
                        style: TextStyle(
                          color: feria.estado == 'ARCHIVADA' ? AppTheme.gris : Colors.white,
                          fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                        ),
                      ),
                      subtitle: Text(feria.estado, style: TextStyle(color: feria.estado == 'ARCHIVADA' ? AppTheme.gris : Colors.white70)),
                      selected: isSelected,
                      selectedTileColor: AppTheme.surface.withOpacity(0.5),
                      onTap: () => onFeriaSelected(feria),
                    );
                  },
                ),
        ),
      ],
    );
  }
}