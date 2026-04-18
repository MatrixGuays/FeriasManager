// lib/screens/feriantes_screen.dart
// Pantalla de feriantes. Muestra asignaciones con formato adecuado.
import 'package:flutter/material.dart';
import '../services/api_client.dart';
import '../models/feriante.dart';
import '../models/asignacion.dart';
import '../widgets/feriantes/feriante_list.dart';
import '../widgets/feriantes/feriante_form.dart';
import '../theme/app_theme.dart';
import '../utils/snackbar_helper.dart';

enum FormMode { none, creating, editing }

class FeriantesScreen extends StatefulWidget {
  const FeriantesScreen({super.key});

  @override
  _FeriantesScreenState createState() => _FeriantesScreenState();
}

class _FeriantesScreenState extends State<FeriantesScreen> {
  List<Feriante> _feriantes = [];
  bool _isLoading = true;
  int? _selectedFerianteId;
  FerianteDetalle? _selectedFerianteDetalle;
  FormMode _formMode = FormMode.none;
  FerianteDetalle? _ferianteParaEditar;
  List<Asignacion> _asignaciones = [];
  bool _cargandoAsignaciones = false;

  @override
  void initState() {
    super.initState();
    _cargarFeriantes();
  }

  Future<void> _cargarFeriantes() async {
    setState(() => _isLoading = true);
    try {
      final response = await ApiClient.get('/feriantes');
      _feriantes = (response as List).map((e) => Feriante.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar feriantes: $e');
    } finally {
      setState(() => _isLoading = false);
    }
  }

  Future<void> _cargarDetalleFeriante(int id) async {
    setState(() {
      _selectedFerianteId = id;
      _formMode = FormMode.none;
      _ferianteParaEditar = null;
      _asignaciones = [];
    });
    try {
      final response = await ApiClient.get('/feriantes/$id');
      _selectedFerianteDetalle = FerianteDetalle.fromJson(response);
      _cargarAsignaciones(id);
    } catch (e) {
      showError(context, 'Error al cargar detalle: $e');
    }
  }

  Future<void> _cargarAsignaciones(int ferianteId) async {
    setState(() => _cargandoAsignaciones = true);
    try {
      final response = await ApiClient.get('/feriantes/$ferianteId/asignaciones');
      _asignaciones = (response as List).map((e) => Asignacion.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar asignaciones: $e');
    } finally {
      setState(() => _cargandoAsignaciones = false);
    }
  }

  Future<void> _guardarNuevoFeriante(Map<String, dynamic> data) async {
    try {
      final response = await ApiClient.post('/feriantes', data);
      if (response['success'] == true) {
        _formMode = FormMode.none;
        _cargarFeriantes();
        showSuccess(context, 'Feriante creado');
      }
    } catch (e) {
      showError(context, 'Error al crear: $e');
    }
  }

  Future<void> _actualizarFeriante(int id, Map<String, dynamic> data) async {
    try {
      final response = await ApiClient.put('/feriantes/$id', data);
      if (response['success'] == true) {
        _formMode = FormMode.none;
        _cargarFeriantes();
        _cargarDetalleFeriante(id);
        showSuccess(context, 'Feriante actualizado');
      }
    } catch (e) {
      showError(context, 'Error al actualizar: $e');
    }
  }

  Future<void> _archivarFeriante(int id) async {
    try {
      final response = await ApiClient.post('/feriantes/$id/archivar', {});
      if (response['success'] == true) {
        _cargarFeriantes();
        setState(() {
          _selectedFerianteId = null;
          _selectedFerianteDetalle = null;
          _formMode = FormMode.none;
        });
        showSuccess(context, 'Feriante archivado');
      }
    } catch (e) {
      showError(context, 'Error al archivar: $e');
    }
  }

  Future<void> _cancelarAsignacion(int asignacionId) async {
    final confirm = await showDialog<bool>(
      context: context,
      builder: (_) => AlertDialog(
        title: const Text('Cancelar asignación'),
        content: const Text('¿Está seguro?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('No')),
          ElevatedButton(
            onPressed: () => Navigator.pop(context, true),
            style: ElevatedButton.styleFrom(backgroundColor: AppTheme.rojo),
            child: const Text('Sí, cancelar'),
          ),
        ],
      ),
    );
    if (confirm != true) return;
    try {
      final response = await ApiClient.post('/asignaciones/$asignacionId/cancelar', {});
      if (response['success'] == true) {
        showSuccess(context, 'Asignación cancelada');
        if (_selectedFerianteId != null) _cargarAsignaciones(_selectedFerianteId!);
      }
    } catch (e) {
      showError(context, 'Error al cancelar: $e');
    }
  }

  void _abrirFormularioNuevo() {
    setState(() {
      _formMode = FormMode.creating;
      _ferianteParaEditar = null;
      _selectedFerianteId = null;
      _selectedFerianteDetalle = null;
    });
  }

  void _abrirFormularioEditar() {
    if (_selectedFerianteDetalle == null) return;
    setState(() => _formMode = FormMode.editing);
    _ferianteParaEditar = _selectedFerianteDetalle;
  }

  void _cancelarFormulario() => setState(() => _formMode = FormMode.none);

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          flex: 3,
          child: Container(
            color: AppTheme.surface,
            child: _isLoading
                ? const Center(child: CircularProgressIndicator())
                : FerianteList(
                    feriantes: _feriantes,
                    selectedFerianteId: _selectedFerianteId,
                    onFerianteSelected: (feriante) => _cargarDetalleFeriante(feriante.id),
                    onNuevoFeriante: _abrirFormularioNuevo,
                  ),
          ),
        ),
        Expanded(
          flex: 7,
          child: Container(
            color: AppTheme.background,
            child: _buildRightPanel(),
          ),
        ),
      ],
    );
  }

  Widget _buildRightPanel() {
    if (_formMode == FormMode.creating) {
      return FerianteForm(onGuardar: _guardarNuevoFeriante, onCancelar: _cancelarFormulario);
    }
    if (_formMode == FormMode.editing && _ferianteParaEditar != null) {
      return FerianteForm(
        feriante: _ferianteParaEditar!,
        onGuardar: (data) => _actualizarFeriante(_ferianteParaEditar!.id, data),
        onCancelar: _cancelarFormulario,
      );
    }
    if (_selectedFerianteDetalle == null) {
      return const Center(child: Text('Seleccioná un feriante para ver su detalle'));
    }
    final f = _selectedFerianteDetalle!;
    final asignacionesActivas = _asignaciones.where((a) => a.estado == 'ACTIVA').toList();

    return SingleChildScrollView(
      padding: const EdgeInsets.all(24.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('${f.nombre} ${f.apellido}', style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Text('Estado: ${f.estado}'),
          Text('Teléfono: ${f.telefono}'),
          Text('Rubro: ${f.rubro.isEmpty ? 'No especificado' : f.rubro}'),
          Text('Creado: ${f.fechaCreacion}'),
          if (f.fechaArchivado != null) Text('Archivado: ${f.fechaArchivado}'),
          const SizedBox(height: 24),

          const Text('Asignaciones activas', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          if (_cargandoAsignaciones) const Center(child: CircularProgressIndicator())
          else if (asignacionesActivas.isEmpty) const Text('Este feriante no tiene asignaciones activas.')
          else
            ListView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: asignacionesActivas.length,
              itemBuilder: (context, index) {
                final a = asignacionesActivas[index];
                String subtitulo;
                if (a.tipo == 'REGULAR') {
                  // Regular: mostrar días
                  String dias = a.diasSemana?.join(', ') ?? '';
                  subtitulo = 'Regular - ${a.fechaInicio} - Días: $dias';
                } else {
                  // Ocasional: mostrar fecha formateada
                  subtitulo = 'Ocasional - ${a.fechaTexto ?? a.fechaInicio}';
                }
                return Card(
                  color: AppTheme.surface,
                  margin: const EdgeInsets.symmetric(vertical: 4),
                  child: ListTile(
                    title: Text('${a.feriaNombre} - Puesto ${a.puestoNumero} (${a.categoriaNombre})'),
                    subtitle: Text(subtitulo),
                    trailing: IconButton(
                      icon: const Icon(Icons.cancel, color: AppTheme.rojo),
                      onPressed: () => _cancelarAsignacion(a.id),
                    ),
                  ),
                );
              },
            ),

          const SizedBox(height: 24),
          Wrap(
            spacing: 16,
            children: [
              ElevatedButton(
                onPressed: f.estado == 'ACTIVO' ? _abrirFormularioEditar : null,
                child: const Text('Editar'),
              ),
              if (f.estado == 'ACTIVO')
                ElevatedButton(
                  onPressed: () => _archivarFeriante(f.id),
                  style: ElevatedButton.styleFrom(backgroundColor: AppTheme.rojo),
                  child: const Text('Archivar'),
                ),
            ],
          ),
        ],
      ),
    );
  }
}