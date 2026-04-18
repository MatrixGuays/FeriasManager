// lib/screens/archivo_screen.dart
// Módulo Archivo: muestra listas de ferias y feriantes con búsqueda.
// Incluye botones para restaurar (ACTIVO) y eliminar permanentemente.
// Al restaurar o eliminar, notifica al RestauracionProvider y recarga datos localmente.

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/api_client.dart';
import '../models/feria.dart';
import '../models/feriante.dart';
import '../theme/app_theme.dart';
import '../utils/snackbar_helper.dart';
import '../providers/restauracion_provider.dart';

class ArchivoScreen extends StatefulWidget {
  const ArchivoScreen({super.key});

  @override
  _ArchivoScreenState createState() => _ArchivoScreenState();
}

class _ArchivoScreenState extends State<ArchivoScreen> {
  List<Feria> _ferias = [];
  List<Feriante> _feriantes = [];
  List<Feria> _filteredFerias = [];
  List<Feriante> _filteredFeriantes = [];
  final TextEditingController _searchFeriasController = TextEditingController();
  final TextEditingController _searchFeriantesController = TextEditingController();
  dynamic _selectedItem;
  String _selectedType = '';
  bool _isLoading = true;

  int _ultimoContador = 0;

  @override
  void initState() {
    super.initState();
    _cargarDatos();
    _searchFeriasController.addListener(_filterFerias);
    _searchFeriantesController.addListener(_filterFeriantes);
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final restauracionProvider = Provider.of<RestauracionProvider>(context);
    if (restauracionProvider.contador != _ultimoContador) {
      _ultimoContador = restauracionProvider.contador;
      _cargarDatos();
    }
  }

  @override
  void dispose() {
    _searchFeriasController.dispose();
    _searchFeriantesController.dispose();
    super.dispose();
  }

  Future<void> _cargarDatos() async {
    setState(() => _isLoading = true);
    try {
      final feriasResp = await ApiClient.get('/ferias');
      final feriantesResp = await ApiClient.get('/feriantes');
      setState(() {
        _ferias = (feriasResp as List).map((e) => Feria.fromJson(e)).toList();
        _feriantes = (feriantesResp as List).map((e) => Feriante.fromJson(e)).toList();
        _filteredFerias = _ferias;
        _filteredFeriantes = _feriantes;
        _isLoading = false;
      });
    } catch (e) {
      setState(() => _isLoading = false);
      showError(context, 'Error al cargar datos: $e');
    }
  }

  void _filterFerias() {
    final query = _searchFeriasController.text.toLowerCase().trim();
    setState(() {
      if (query.isEmpty) {
        _filteredFerias = _ferias;
      } else {
        _filteredFerias = _ferias.where((f) => f.nombre.toLowerCase().contains(query)).toList();
      }
    });
  }

  void _filterFeriantes() {
    final query = _searchFeriantesController.text.toLowerCase().trim();
    setState(() {
      if (query.isEmpty) {
        _filteredFeriantes = _feriantes;
      } else {
        _filteredFeriantes = _feriantes.where((f) {
          final fullName = '${f.nombre} ${f.apellido}'.toLowerCase();
          return fullName.contains(query) || f.rubro.toLowerCase().contains(query);
        }).toList();
      }
    });
  }

  Future<void> _restaurarItem(dynamic item, String type) async {
    try {
      final response = await ApiClient.post('/$type/${item.id}/restaurar', {});
      if (response['success'] == true) {
        Provider.of<RestauracionProvider>(context, listen: false).notificarCambio();
        await _cargarDatos();
        showSuccess(context, 'Restaurado correctamente');
      }
    } catch (e) {
      showError(context, 'Error al restaurar: $e');
    }
  }

  Future<void> _eliminarItem(dynamic item, String type) async {
    final confirm = await showDialog<bool>(
      context: context,
      builder: (_) => AlertDialog(
        title: const Text('Eliminar permanentemente'),
        content: Text(
          '¿Está seguro de eliminar ${type == 'ferias' ? 'la feria' : 'el feriante'} "${type == 'ferias' ? item.nombre : '${item.nombre} ${item.apellido}'}"?\n\nEsta acción es irreversible.',
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancelar')),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            style: ElevatedButton.styleFrom(backgroundColor: AppTheme.rojo),
            child: const Text('Eliminar'),
          ),
        ],
      ),
    );
    if (confirm != true) return;

    try {
      final response = await ApiClient.delete('/$type/${item.id}');
      if (response['success'] == true) {
        Provider.of<RestauracionProvider>(context, listen: false).notificarCambio();
        await _cargarDatos();
        showSuccess(context, 'Eliminado correctamente');
        if (_selectedItem == item) {
          setState(() {
            _selectedItem = null;
            _selectedType = '';
          });
        }
      }
    } catch (e) {
      if (e.toString().contains('HAS_DEPENDENCIES')) {
        showError(context, 'No se puede eliminar porque tiene asignaciones');
      } else {
        showError(context, 'Error: $e');
      }
    }
  }

  void _seleccionarItem(dynamic item, String type) {
    setState(() {
      _selectedItem = item;
      _selectedType = type;
    });
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoading) {
      return const Center(child: CircularProgressIndicator());
    }

    return Row(
      children: [
        Expanded(
          flex: 3,
          child: Container(
            color: AppTheme.surface,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Padding(
                  padding: EdgeInsets.all(16.0),
                  child: Text('Ferias', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                ),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16.0),
                  child: TextField(
                    controller: _searchFeriasController,
                    decoration: InputDecoration(
                      hintText: 'Buscar feria...',
                      prefixIcon: const Icon(Icons.search),
                      border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
                      filled: true,
                      fillColor: Colors.white10,
                    ),
                    style: const TextStyle(color: Colors.white),
                  ),
                ),
                const SizedBox(height: 8),
                Expanded(
                  flex: 3,
                  child: _filteredFerias.isEmpty
                      ? const Center(child: Text('No hay ferias'))
                      : ListView.builder(
                          itemCount: _filteredFerias.length,
                          itemBuilder: (context, index) {
                            final feria = _filteredFerias[index];
                            final isSelected = _selectedItem == feria && _selectedType == 'ferias';
                            return ListTile(
                              title: Text(
                                feria.nombre,
                                style: TextStyle(
                                  color: feria.estado == 'ARCHIVADA' ? AppTheme.gris : Colors.white,
                                  fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                                ),
                              ),
                              subtitle: Text(feria.estado),
                              selected: isSelected,
                              selectedTileColor: AppTheme.primary.withOpacity(0.3),
                              onTap: () => _seleccionarItem(feria, 'ferias'),
                              trailing: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  if (feria.estado == 'ARCHIVADA')
                                    IconButton(
                                      icon: const Icon(Icons.restore, color: AppTheme.verde),
                                      onPressed: () => _restaurarItem(feria, 'ferias'),
                                      tooltip: 'Restaurar',
                                    ),
                                  IconButton(
                                    icon: const Icon(Icons.delete, color: AppTheme.rojo),
                                    onPressed: () => _eliminarItem(feria, 'ferias'),
                                    tooltip: 'Eliminar permanentemente',
                                  ),
                                ],
                              ),
                            );
                          },
                        ),
                ),
                const Divider(height: 32),

                const Padding(
                  padding: EdgeInsets.all(16.0),
                  child: Text('Feriantes', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                ),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16.0),
                  child: TextField(
                    controller: _searchFeriantesController,
                    decoration: InputDecoration(
                      hintText: 'Buscar feriante...',
                      prefixIcon: const Icon(Icons.search),
                      border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
                      filled: true,
                      fillColor: Colors.white10,
                    ),
                    style: const TextStyle(color: Colors.white),
                  ),
                ),
                const SizedBox(height: 8),
                Expanded(
                  flex: 4,
                  child: _filteredFeriantes.isEmpty
                      ? const Center(child: Text('No hay feriantes'))
                      : ListView.builder(
                          itemCount: _filteredFeriantes.length,
                          itemBuilder: (context, index) {
                            final feriante = _filteredFeriantes[index];
                            final isSelected = _selectedItem == feriante && _selectedType == 'feriantes';
                            return ListTile(
                              title: Text(
                                '${feriante.nombre} ${feriante.apellido}',
                                style: TextStyle(
                                  color: feriante.estado == 'ARCHIVADO' ? AppTheme.gris : Colors.white,
                                  fontWeight: isSelected ? FontWeight.bold : FontWeight.normal,
                                ),
                              ),
                              subtitle: Text('${feriante.rubro} - ${feriante.estado}'),
                              selected: isSelected,
                              selectedTileColor: AppTheme.primary.withOpacity(0.3),
                              onTap: () => _seleccionarItem(feriante, 'feriantes'),
                              trailing: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  if (feriante.estado == 'ARCHIVADO')
                                    IconButton(
                                      icon: const Icon(Icons.restore, color: AppTheme.verde),
                                      onPressed: () => _restaurarItem(feriante, 'feriantes'),
                                      tooltip: 'Restaurar',
                                    ),
                                  IconButton(
                                    icon: const Icon(Icons.delete, color: AppTheme.rojo),
                                    onPressed: () => _eliminarItem(feriante, 'feriantes'),
                                    tooltip: 'Eliminar permanentemente',
                                  ),
                                ],
                              ),
                            );
                          },
                        ),
                ),
              ],
            ),
          ),
        ),
        Expanded(
          flex: 7,
          child: Container(
            color: AppTheme.background,
            child: _buildDetailPanel(),
          ),
        ),
      ],
    );
  }

  Widget _buildDetailPanel() {
    if (_selectedItem == null) {
      return const Center(child: Text('Seleccione un elemento para ver su historial'));
    }

    if (_selectedType == 'ferias') {
      final f = _selectedItem as Feria;
      return SingleChildScrollView(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(f.nombre, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),
            Text('Estado: ${f.estado}'),
            Text('Creada: ${f.fechaCreacion}'),
            if (f.fechaArchivado != null) Text('Archivada: ${f.fechaArchivado}'),
            const SizedBox(height: 16),
            const Text('Configuraciones históricas:', style: TextStyle(fontSize: 18)),
          ],
        ),
      );
    } else {
      final fer = _selectedItem as Feriante;
      return SingleChildScrollView(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('${fer.nombre} ${fer.apellido}', style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),
            Text('Estado: ${fer.estado}'),
            Text('Teléfono: ${fer.telefono}'),
            Text('Rubro: ${fer.rubro}'),
            Text('Creado: ${fer.fechaCreacion}'),
            if (fer.fechaArchivado != null) Text('Archivado: ${fer.fechaArchivado}'),
            const SizedBox(height: 16),
            const Text('Asignaciones históricas:', style: TextStyle(fontSize: 18)),
          ],
        ),
      );
    }
  }
}