// lib/widgets/feriantes/feriante_list.dart
// Lista de feriantes con barra de búsqueda.
import 'package:flutter/material.dart';
import '../../models/feriante.dart';
import '../../theme/app_theme.dart';

class FerianteList extends StatefulWidget {
  final List<Feriante> feriantes;
  final int? selectedFerianteId;
  final Function(Feriante) onFerianteSelected;
  final VoidCallback onNuevoFeriante;

  const FerianteList({
    Key? key,
    required this.feriantes,
    this.selectedFerianteId,
    required this.onFerianteSelected,
    required this.onNuevoFeriante,
  }) : super(key: key);

  @override
  _FerianteListState createState() => _FerianteListState();
}

class _FerianteListState extends State<FerianteList> {
  final TextEditingController _searchController = TextEditingController();
  List<Feriante> _filteredFeriantes = [];

  @override
  void initState() {
    super.initState();
    _filteredFeriantes = widget.feriantes;
    _searchController.addListener(_filter);
  }

  void _filter() {
    final query = _searchController.text.toLowerCase().trim();
    setState(() {
      if (query.isEmpty) {
        _filteredFeriantes = widget.feriantes;
      } else {
        _filteredFeriantes = widget.feriantes.where((f) {
          final nombreCompleto = '${f.nombre} ${f.apellido}'.toLowerCase();
          final rubro = f.rubro.toLowerCase();
          return nombreCompleto.contains(query) || rubro.contains(query);
        }).toList();
      }
    });
  }

  @override
  void dispose() {
    _searchController.removeListener(_filter);
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.all(16.0),
          child: ElevatedButton(onPressed: widget.onNuevoFeriante, child: const Text('Nuevo feriante')),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16.0, vertical: 8.0),
          child: TextField(
            controller: _searchController,
            decoration: InputDecoration(
              hintText: 'Buscar por nombre, apellido o rubro...',
              prefixIcon: const Icon(Icons.search),
              border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
              filled: true,
              fillColor: Colors.white10,
            ),
            style: const TextStyle(color: Colors.white),
          ),
        ),
        Expanded(
          child: _filteredFeriantes.isEmpty
              ? const Center(child: Text('No hay feriantes que coincidan'))
              : ListView.builder(
                  itemCount: _filteredFeriantes.length,
                  itemBuilder: (context, index) {
                    final f = _filteredFeriantes[index];
                    final isSelected = f.id == widget.selectedFerianteId;
                    return ListTile(
                      title: Text(
                        '${f.nombre} ${f.apellido}',
                        style: TextStyle(
                          color: f.estado == 'ARCHIVADO' ? AppTheme.gris : Colors.white,
                          fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                        ),
                      ),
                      subtitle: Text(f.estado, style: TextStyle(color: f.estado == 'ARCHIVADO' ? AppTheme.gris : Colors.white70)),
                      selected: isSelected,
                      selectedTileColor: AppTheme.surface.withOpacity(0.5),
                      onTap: () => widget.onFerianteSelected(f),
                    );
                  },
                ),
        ),
      ],
    );
  }
}