// lib/screens/ferias_screen.dart
// Pantalla principal de Ferias. Muestra lista a la izquierda, detalle y matriz a la derecha.
// Escucha el RestauracionProvider para recargar datos cuando se restaura una feria desde Archivo.
// Al crear, archivar o restaurar, notifica al RestauracionProvider para que otras pantallas se actualicen.

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/api_client.dart';
import '../models/feria.dart';
import '../models/puesto_estado.dart';
import '../widgets/ferias/feria_list.dart';
import '../widgets/ferias/feria_form.dart';
import '../widgets/ferias/puesto_matrix.dart';
import '../widgets/asignaciones/asignacion_dialog.dart';
import '../theme/app_theme.dart';
import '../utils/snackbar_helper.dart';
import '../providers/restauracion_provider.dart';

enum FormMode { none, creating, editing }

class FeriasScreen extends StatefulWidget {
  const FeriasScreen({super.key});

  @override
  _FeriasScreenState createState() => _FeriasScreenState();
}

class _FeriasScreenState extends State<FeriasScreen> {
  List<Feria> _ferias = [];
  bool _isLoading = true;
  int? _selectedFeriaId;
  FeriaDetalle? _selectedFeriaDetalle;
  FormMode _formMode = FormMode.none;
  FeriaDetalle? _feriaParaEditar;
  List<PuestoEstado> _puestos = [];
  bool _cargandoPuestos = false;
  String? _diaSeleccionado;

  int _ultimoContador = 0;

  @override
  void initState() {
    super.initState();
    _cargarFerias();
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final restauracionProvider = Provider.of<RestauracionProvider>(context);
    if (restauracionProvider.contador != _ultimoContador) {
      _ultimoContador = restauracionProvider.contador;
      _cargarFerias();
      if (_selectedFeriaId != null) {
        _cargarDetalleFeria(_selectedFeriaId!);
      }
    }
  }

  Future<void> _cargarFerias() async {
    setState(() => _isLoading = true);
    try {
      final response = await ApiClient.get('/ferias');
      _ferias = (response as List).map((e) => Feria.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar ferias: $e');
    } finally {
      setState(() => _isLoading = false);
    }
  }

  Future<void> _cargarDetalleFeria(int id) async {
    setState(() {
      _selectedFeriaId = id;
      _formMode = FormMode.none;
      _feriaParaEditar = null;
      _puestos = [];
      _diaSeleccionado = null;
    });
    try {
      final response = await ApiClient.get('/ferias/$id');
      _selectedFeriaDetalle = FeriaDetalle.fromJson(response);
      if (_selectedFeriaDetalle!.diasFuncionamiento.isNotEmpty) {
        _diaSeleccionado = _selectedFeriaDetalle!.diasFuncionamiento.first;
        _cargarPuestos(id, _diaSeleccionado!);
      }
    } catch (e) {
      showError(context, 'Error al cargar detalle: $e');
    }
  }

  Future<void> _cargarPuestos(int feriaId, String dia) async {
    setState(() => _cargandoPuestos = true);
    try {
      final response = await ApiClient.get('/ferias/$feriaId/puestos?dia=$dia');
      _puestos = (response as List).map((e) => PuestoEstado.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar puestos: $e');
    } finally {
      setState(() => _cargandoPuestos = false);
    }
  }

  Future<void> _guardarNuevaFeria(Map<String, dynamic> data) async {
    try {
      final response = await ApiClient.post('/ferias', data);
      if (response['success'] == true) {
        _formMode = FormMode.none;
        _cargarFerias();
        // Notificar a otras pantallas (calendario, finanzas) que hubo un cambio
        Provider.of<RestauracionProvider>(context, listen: false).notificarCambio();
        showSuccess(context, 'Feria creada');
      }
    } catch (e) {
      showError(context, 'Error al crear: $e');
    }
  }

  Future<void> _actualizarFeria(int id, Map<String, dynamic> data) async {
    try {
      final response = await ApiClient.put('/ferias/$id', data);
      if (response['success'] == true) {
        _formMode = FormMode.none;
        _cargarFerias();
        _cargarDetalleFeria(id);
        Provider.of<RestauracionProvider>(context, listen: false).notificarCambio();
        showSuccess(context, 'Feria actualizada');
      }
    } catch (e) {
      showError(context, 'Error al actualizar: $e');
    }
  }

  Future<void> _archivarFeria(int id) async {
    try {
      final response = await ApiClient.post('/ferias/$id/archivar', {});
      if (response['success'] == true) {
        Provider.of<RestauracionProvider>(context, listen: false).notificarCambio();
        _cargarFerias();
        setState(() {
          _selectedFeriaId = null;
          _selectedFeriaDetalle = null;
          _puestos = [];
          _diaSeleccionado = null;
        });
        showSuccess(context, 'Feria archivada');
      }
    } catch (e) {
      showError(context, 'Error al archivar: $e');
    }
  }

  void _abrirFormularioNuevo() {
    setState(() {
      _formMode = FormMode.creating;
      _feriaParaEditar = null;
      _selectedFeriaId = null;
      _selectedFeriaDetalle = null;
      _puestos = [];
    });
  }

  void _abrirFormularioEditar() {
    if (_selectedFeriaDetalle == null) return;
    setState(() => _formMode = FormMode.editing);
    _feriaParaEditar = _selectedFeriaDetalle;
  }

  void _cancelarFormulario() => setState(() => _formMode = FormMode.none);

  void _abrirAsignacion(int puestoNumero) async {
    if (_selectedFeriaDetalle == null) return;
    if (_selectedFeriaDetalle!.estado != 'ACTIVA') {
      showInfo(context, 'No se pueden asignar puestos en una feria archivada');
      return;
    }
    final result = await showDialog(
      context: context,
      builder: (_) => AsignacionDialog(
        feriaIdInicial: _selectedFeriaDetalle!.id,
        puestoInicial: puestoNumero,
        feriaDetalle: _selectedFeriaDetalle,
      ),
    );
    if (result == true && _diaSeleccionado != null) {
      _cargarPuestos(_selectedFeriaDetalle!.id, _diaSeleccionado!);
    }
  }

  Future<void> _cancelarAsignacion(int asignacionId, String feriante) async {
    final confirm = await showDialog<bool>(
      context: context,
      builder: (_) => AlertDialog(
        title: const Text('Cancelar asignación'),
        content: const Text('¿Está seguro? El puesto quedará libre para futuras fechas.'),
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
        if (_diaSeleccionado != null && _selectedFeriaDetalle != null) {
          _cargarPuestos(_selectedFeriaDetalle!.id, _diaSeleccionado!);
        }
      }
    } catch (e) {
      showError(context, 'Error al cancelar: $e');
    }
  }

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
                : FeriaList(
                    ferias: _ferias,
                    selectedFeriaId: _selectedFeriaId,
                    onFeriaSelected: (feria) => _cargarDetalleFeria(feria.id),
                    onNuevaFeria: _abrirFormularioNuevo,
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
      return FeriaForm(onGuardar: _guardarNuevaFeria, onCancelar: _cancelarFormulario);
    }
    if (_formMode == FormMode.editing && _feriaParaEditar != null) {
      return FeriaForm(
        feria: _feriaParaEditar!,
        onGuardar: (data) => _actualizarFeria(_feriaParaEditar!.id, data),
        onCancelar: _cancelarFormulario,
      );
    }
    if (_selectedFeriaDetalle == null) {
      return const Center(child: Text('Seleccioná una feria para ver su detalle'));
    }
    final f = _selectedFeriaDetalle!;
    final config = f.configuraciones.last;
    final bool esActiva = f.estado == 'ACTIVA';

    return SingleChildScrollView(
      padding: const EdgeInsets.all(24.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(f.nombre, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Text('Estado: ${f.estado}'),
          Text('Días: ${f.diasFuncionamiento.join(', ')}'),
          Text('Creada: ${f.fechaCreacion}'),
          if (f.fechaArchivado != null) Text('Archivada: ${f.fechaArchivado}'),
          const Divider(height: 32),
          Text('Configuración vigente desde ${config.fechaInicioVigencia}'),
          Text('Total de puestos: ${config.totalPuestos}'),
          const SizedBox(height: 8),
          const Text('Categorías:'),
          ...config.categorias.map((c) => Padding(
            padding: const EdgeInsets.only(left: 16, top: 4),
            child: Text('• ${c.nombre}: ${c.puestosAsignados} puestos, \$${c.precio}'),
          )),
          const SizedBox(height: 24),

          const Text('Ver puestos para:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            children: f.diasFuncionamiento.map((dia) {
              return FilterChip(
                label: Text(dia),
                selected: _diaSeleccionado == dia,
                onSelected: (selected) {
                  setState(() {
                    _diaSeleccionado = selected ? dia : null;
                    if (_diaSeleccionado != null) {
                      _cargarPuestos(f.id, _diaSeleccionado!);
                    } else {
                      _puestos = [];
                    }
                  });
                },
              );
            }).toList(),
          ),
          const SizedBox(height: 16),

          const Text('Puestos:', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          if (_cargandoPuestos) const Center(child: CircularProgressIndicator())
          else if (_diaSeleccionado == null) const Text('Seleccione un día para ver los puestos')
          else if (_puestos.isNotEmpty)
            PuestoMatrix(
              puestos: _puestos,
              onPuestoTap: esActiva ? _abrirAsignacion : null,
              onPuestoOcupadoTap: _cancelarAsignacion,
            )
          else const Text('No se pudo cargar la información de puestos'),

          const SizedBox(height: 24),
          Wrap(
            spacing: 16,
            children: [
              ElevatedButton(
                onPressed: esActiva ? _abrirFormularioEditar : null,
                child: const Text('Editar'),
              ),
              if (esActiva)
                ElevatedButton(
                  onPressed: () => _archivarFeria(f.id),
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