// lib/widgets/asignaciones/asignacion_dialog.dart
// Diálogo para crear asignaciones (regular u ocasional) basado en días de la semana.
// Recibe la feria preseleccionada y opcionalmente un puesto.
import 'package:flutter/material.dart';
import '../../services/api_client.dart';
import '../../models/feria.dart';
import '../../models/feriante.dart';
import '../../models/puesto_estado.dart';
import '../../theme/app_theme.dart';
import '../../utils/snackbar_helper.dart';

class AsignacionDialog extends StatefulWidget {
  final int? feriaIdInicial;
  final int? puestoInicial;
  final FeriaDetalle? feriaDetalle;

  const AsignacionDialog({Key? key, this.feriaIdInicial, this.puestoInicial, this.feriaDetalle}) : super(key: key);

  @override
  _AsignacionDialogState createState() => _AsignacionDialogState();
}

class _AsignacionDialogState extends State<AsignacionDialog> {
  int? _feriaId;
  String? _feriaNombre;
  final Set<String> _diasSeleccionados = {};
  int? _puestoNumero;
  int? _ferianteId;
  String? _tipo;
  int? _categoriaId;

  List<Feria> _ferias = [];
  List<Feriante> _feriantes = [];
  List<PuestoEstado> _puestos = [];
  FeriaDetalle? _feriaDetalle;
  bool _cargandoFerias = false, _cargandoFeriantes = false, _cargandoPuestos = false, _cargandoDetalle = false;

  final TextEditingController _searchFerianteController = TextEditingController();
  List<Feriante> _feriantesFiltrados = [];

  @override
  void initState() {
    super.initState();
    _feriaId = widget.feriaIdInicial;
    _puestoNumero = widget.puestoInicial;
    _feriaDetalle = widget.feriaDetalle;

    if (_feriaDetalle != null) _feriaNombre = _feriaDetalle!.nombre;

    _cargarFerias();
    _cargarFeriantes();

    if (_feriaId != null && _feriaDetalle == null) {
      _cargarDetalleFeria();
    } else if (_feriaId != null && _feriaDetalle != null) {
      // Esperar a que se seleccione un día para cargar puestos
    }

    _searchFerianteController.addListener(_filtrarFeriantes);
  }

  @override
  void dispose() {
    _searchFerianteController.dispose();
    super.dispose();
  }

  void _filtrarFeriantes() {
    final query = _searchFerianteController.text.toLowerCase().trim();
    setState(() {
      _feriantesFiltrados = query.isEmpty
          ? _feriantes
          : _feriantes.where((f) =>
              '${f.nombre} ${f.apellido}'.toLowerCase().contains(query) ||
              f.rubro.toLowerCase().contains(query)).toList();
    });
  }

  Future<void> _cargarDetalleFeria() async {
    if (_feriaId == null) return;
    setState(() => _cargandoDetalle = true);
    try {
      final response = await ApiClient.get('/ferias/$_feriaId');
      _feriaDetalle = FeriaDetalle.fromJson(response);
      _feriaNombre = _feriaDetalle!.nombre;
    } catch (e) {
      showError(context, 'Error al cargar datos de la feria');
    } finally {
      setState(() => _cargandoDetalle = false);
    }
  }

  Future<void> _cargarFerias() async {
    setState(() => _cargandoFerias = true);
    try {
      final response = await ApiClient.get('/ferias');
      _ferias = (response as List)
          .map((e) => Feria.fromJson(e))
          .where((f) => f.estado == 'ACTIVA')
          .toList();
    } catch (e) {
      showError(context, 'Error al cargar ferias');
    } finally {
      setState(() => _cargandoFerias = false);
    }
  }

  Future<void> _cargarFeriantes() async {
    setState(() => _cargandoFeriantes = true);
    try {
      final response = await ApiClient.get('/feriantes');
      _feriantes = (response as List)
          .map((e) => Feriante.fromJson(e))
          .where((f) => f.estado == 'ACTIVO')
          .toList();
      _feriantesFiltrados = _feriantes;
    } catch (e) {
      showError(context, 'Error al cargar feriantes');
    } finally {
      setState(() => _cargandoFeriantes = false);
    }
  }

  Future<void> _cargarPuestos(String dia) async {
    if (_feriaId == null || _feriaDetalle == null) return;
    setState(() => _cargandoPuestos = true);
    try {
      final response = await ApiClient.get('/ferias/$_feriaId/puestos?dia=$dia');
      _puestos = (response as List).map((e) => PuestoEstado.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar puestos');
    } finally {
      setState(() => _cargandoPuestos = false);
    }
  }

  int? _obtenerCategoriaIdPorNombre(String categoriaNombre) {
    if (_feriaDetalle == null) return null;
    final config = _feriaDetalle!.configuraciones.last;
    for (var c in config.categorias) {
      if (c.nombre == categoriaNombre) return c.id;
    }
    return null;
  }

  Future<void> _guardarAsignacion() async {
    if (_feriaId == null) { showError(context, 'Debe seleccionar una feria'); return; }
    if (_diasSeleccionados.isEmpty) { showError(context, 'Debe seleccionar al menos un día'); return; }
    if (_tipo == 'OCASIONAL' && _diasSeleccionados.length != 1) { showError(context, 'Para ocasional debe seleccionar un solo día'); return; }
    if (_puestoNumero == null) { showError(context, 'Debe seleccionar un puesto'); return; }
    if (_ferianteId == null) { showError(context, 'Debe seleccionar un feriante'); return; }
    if (_tipo == null) { showError(context, 'Debe seleccionar el tipo'); return; }

    final puesto = _puestos.firstWhere((p) => p.numero == _puestoNumero);
    _categoriaId = _obtenerCategoriaIdPorNombre(puesto.categoria);
    if (_categoriaId == null) { showError(context, 'No se pudo determinar la categoría'); return; }

    final data = {
      'feriaId': _feriaId,
      'ferianteId': _ferianteId,
      'categoriaId': _categoriaId,
      'puestoNumero': _puestoNumero,
      'tipo': _tipo,
      'diasSemana': _diasSeleccionados.toList(),
      // fechaInicio es opcional; el backend usará la actual
    };

    try {
      final response = await ApiClient.post('/asignaciones', data);
      if (response['success'] == true) {
        Navigator.pop(context, true);
        showSuccess(context, 'Asignación creada');
      }
    } catch (e) {
      showError(context, 'Error al crear asignación: $e');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Dialog(
      child: Container(
        width: 800,
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text('Nueva asignación', style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
            const Divider(),
            Expanded(
              child: SingleChildScrollView(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    // Feria
                    const Text('Feria:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
                    const SizedBox(height: 4),
                    if (_feriaDetalle != null)
                      Row(
                        children: [
                          Expanded(child: Text(_feriaNombre ?? '')),
                          TextButton(
                            onPressed: () {
                              setState(() {
                                _feriaId = null;
                                _feriaDetalle = null;
                                _feriaNombre = null;
                                _puestos = [];
                                _puestoNumero = null;
                                _diasSeleccionados.clear();
                              });
                            },
                            child: const Text('Cambiar'),
                          ),
                        ],
                      )
                    else if (_cargandoDetalle)
                      const Center(child: CircularProgressIndicator())
                    else if (_cargandoFerias)
                      const Center(child: CircularProgressIndicator())
                    else
                      DropdownButton<int>(
                        isExpanded: true,
                        hint: const Text('Seleccione una feria'),
                        value: _feriaId,
                        items: _ferias.map((f) => DropdownMenuItem<int>(value: f.id, child: Text(f.nombre))).toList(),
                        onChanged: (value) {
                          setState(() {
                            _feriaId = value;
                            _feriaDetalle = null;
                            _puestos = [];
                            _puestoNumero = null;
                            _diasSeleccionados.clear();
                          });
                          if (value != null) _cargarDetalleFeria();
                        },
                      ),
                    const SizedBox(height: 16),

                    // Días de asistencia
                    if (_feriaDetalle != null) ...[
                      const Text('Días de asistencia:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
                      const SizedBox(height: 4),
                      Wrap(
                        spacing: 8,
                        children: _feriaDetalle!.diasFuncionamiento.map((dia) {
                          return FilterChip(
                            label: Text(dia),
                            selected: _diasSeleccionados.contains(dia),
                            onSelected: (selected) {
                              setState(() {
                                if (selected) {
                                  _diasSeleccionados.add(dia);
                                  // Cargar puestos para el primer día seleccionado (opcional)
                                  if (_puestos.isEmpty) _cargarPuestos(dia);
                                } else {
                                  _diasSeleccionados.remove(dia);
                                  if (_diasSeleccionados.isEmpty) {
                                    _puestos = [];
                                    _puestoNumero = null;
                                  } else {
                                    _cargarPuestos(_diasSeleccionados.first);
                                  }
                                }
                              });
                            },
                          );
                        }).toList(),
                      ),
                      const SizedBox(height: 16),
                    ],

                    // Puestos (solo si hay puestos cargados)
                    if (_puestos.isNotEmpty) ...[
                      const Text('Puestos:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
                      const SizedBox(height: 4),
                      if (_cargandoPuestos)
                        const Center(child: CircularProgressIndicator())
                      else
                        GridView.builder(
                          shrinkWrap: true,
                          physics: const NeverScrollableScrollPhysics(),
                          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: 5,
                            crossAxisSpacing: 4,
                            mainAxisSpacing: 4,
                            childAspectRatio: 1.5,
                          ),
                          itemCount: _puestos.length,
                          itemBuilder: (context, index) {
                            final puesto = _puestos[index];
                            return GestureDetector(
                              onTap: puesto.ocupado ? null : () => setState(() => _puestoNumero = puesto.numero),
                              child: Container(
                                decoration: BoxDecoration(
                                  color: puesto.ocupado
                                      ? AppTheme.rojo
                                      : (_puestoNumero == puesto.numero ? AppTheme.azul : AppTheme.verde),
                                  borderRadius: BorderRadius.circular(4),
                                  border: _puestoNumero == puesto.numero ? Border.all(color: Colors.white, width: 2) : null,
                                ),
                                child: Center(
                                  child: Text(
                                    '${puesto.categoria}${puesto.numero}',
                                    style: const TextStyle(color: Colors.black, fontWeight: FontWeight.bold),
                                  ),
                                ),
                              ),
                            );
                          },
                        ),
                      const SizedBox(height: 16),
                    ],

                    // Feriante
                    const Text('Feriante:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
                    const SizedBox(height: 4),
                    if (_cargandoFeriantes) const Center(child: CircularProgressIndicator())
                    else if (_feriantes.isEmpty) const Text('No hay feriantes activos')
                    else ...[
                      TextField(
                        controller: _searchFerianteController,
                        decoration: InputDecoration(
                          hintText: 'Buscar por nombre o rubro',
                          prefixIcon: const Icon(Icons.search),
                          border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
                          filled: true,
                          fillColor: Colors.white10,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Container(
                        height: 200,
                        decoration: BoxDecoration(border: Border.all(color: Colors.white24), borderRadius: BorderRadius.circular(4)),
                        child: ListView.builder(
                          itemCount: _feriantesFiltrados.length,
                          itemBuilder: (context, index) {
                            final f = _feriantesFiltrados[index];
                            return RadioListTile<int>(
                              title: Text('${f.nombre} ${f.apellido} (${f.rubro})'),
                              value: f.id,
                              groupValue: _ferianteId,
                              onChanged: (value) => setState(() => _ferianteId = value),
                            );
                          },
                        ),
                      ),
                    ],
                    const SizedBox(height: 16),

                    // Tipo
                    const Text('Tipo:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
                    const SizedBox(height: 4),
                    Row(
                      children: [
                        Expanded(
                          child: RadioListTile<String>(
                            title: const Text('REGULAR (varios días)'),
                            value: 'REGULAR',
                            groupValue: _tipo,
                            onChanged: (value) => setState(() => _tipo = value),
                          ),
                        ),
                        Expanded(
                          child: RadioListTile<String>(
                            title: const Text('OCASIONAL (un día)'),
                            value: 'OCASIONAL',
                            groupValue: _tipo,
                            onChanged: (value) => setState(() => _tipo = value),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(onPressed: () => Navigator.pop(context), child: const Text('Cancelar')),
                const SizedBox(width: 16),
                ElevatedButton(onPressed: _guardarAsignacion, child: const Text('Guardar')),
              ],
            ),
          ],
        ),
      ),
    );
  }
}