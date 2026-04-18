// lib/screens/finanzas_screen.dart
// Pantalla de Finanzas con resumen y detalles. Escucha el RestauracionProvider para recargar ferias.

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/api_client.dart';
import '../models/feria.dart';
import '../models/resumen_financiero.dart';
import '../models/registro_financiero_detalle.dart';
import '../theme/app_theme.dart';
import '../utils/snackbar_helper.dart';
import '../widgets/finanzas/selector_rango.dart';
import '../widgets/finanzas/dialogo_registro.dart';
import '../providers/restauracion_provider.dart';

class FinanzasScreen extends StatefulWidget {
  const FinanzasScreen({super.key});

  @override
  _FinanzasScreenState createState() => _FinanzasScreenState();
}

class _FinanzasScreenState extends State<FinanzasScreen> {
  List<Feria> _ferias = [];
  final Set<int> _selectedFeriaIds = {};
  bool _isLoadingFerias = true;

  ResumenFinanciero? _resumen;
  bool _cargandoResumen = false;

  List<RegistroFinancieroDetalle> _detalles = [];
  final bool _cargandoDetalles = false;
  String _tipoDetalleMostrado = 'ingresos';

  DateTime? _fechaInicio;
  DateTime? _fechaFin;
  String? _selectedChip;

  int _ultimoContador = 0;

  @override
  void initState() {
    super.initState();
    _cargarFerias();
    final hoy = DateTime.now();
    _fechaInicio = hoy;
    _fechaFin = hoy;
    _selectedChip = 'dia';
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final restauracionProvider = Provider.of<RestauracionProvider>(context);
    if (restauracionProvider.contador != _ultimoContador) {
      _ultimoContador = restauracionProvider.contador;
      _cargarFerias();
      if (_selectedFeriaIds.isNotEmpty) {
        _cargarResumen();
      }
    }
  }

  Future<void> _cargarFerias() async {
    setState(() => _isLoadingFerias = true);
    try {
      final response = await ApiClient.get('/ferias');
      _ferias = (response as List).map((e) => Feria.fromJson(e)).toList();
    } catch (e) {
      showError(context, 'Error al cargar ferias: $e');
    } finally {
      setState(() => _isLoadingFerias = false);
    }
  }

  Future<void> _cargarResumen() async {
    if (_selectedFeriaIds.isEmpty || _fechaInicio == null || _fechaFin == null) {
      setState(() {
        _resumen = null;
        _detalles = [];
      });
      return;
    }

    setState(() => _cargandoResumen = true);
    try {
      final feriasList = _selectedFeriaIds.toList();
      final feriasParam = feriasList.join(',');
      final desde = _fechaInicio!.toIso8601String().split('T')[0];
      final hasta = _fechaFin!.toIso8601String().split('T')[0];

      final resumenResponse = await ApiClient.get('/finanzas/resumen?ferias=$feriasParam&desde=$desde&hasta=$hasta');
      if (resumenResponse['success'] != true) throw Exception('Error al obtener resumen');

      final detallesResponse = await ApiClient.get('/finanzas/detalle?ferias=$feriasParam&desde=$desde&hasta=$hasta');
      if (detallesResponse is! List) throw Exception('Error al obtener detalles');

      setState(() {
        _resumen = ResumenFinanciero.fromJson(resumenResponse['data']);
        _detalles = detallesResponse.map((e) => RegistroFinancieroDetalle.fromJson(e)).toList();
        _cargandoResumen = false;
      });
    } catch (e) {
      setState(() {
        _cargandoResumen = false;
        _resumen = null;
        _detalles = [];
      });
      showError(context, 'Error al cargar datos: $e');
    }
  }

  void _abrirDialogoRegistro(bool esIngreso) {
    if (_selectedFeriaIds.isEmpty) {
      showInfo(context, 'Seleccione al menos una feria');
      return;
    }
    final feriaId = _selectedFeriaIds.first;
    final feriaNombre = _ferias.firstWhere((f) => f.id == feriaId).nombre;

    showDialog(
      context: context,
      builder: (_) => DialogoRegistro(
        tipo: esIngreso ? 'ingreso' : 'gasto',
        feriaId: feriaId,
        feriaNombre: feriaNombre,
        onRegistrado: _cargarResumen,
      ),
    );
  }

  String? _determinarChip(DateTime inicio, DateTime fin) {
    final hoy = DateTime.now();
    if (inicio.year == hoy.year && inicio.month == hoy.month && inicio.day == hoy.day &&
        fin.year == hoy.year && fin.month == hoy.month && fin.day == hoy.day) {
      return 'dia';
    }
    final inicioSemana = hoy.subtract(Duration(days: hoy.weekday - 1));
    final finSemana = inicioSemana.add(const Duration(days: 6));
    if (inicio.year == inicioSemana.year && inicio.month == inicioSemana.month && inicio.day == inicioSemana.day &&
        fin.year == finSemana.year && fin.month == finSemana.month && fin.day == finSemana.day) {
      return 'semana';
    }
    final inicioMes = DateTime(hoy.year, hoy.month, 1);
    final finMes = DateTime(hoy.year, hoy.month + 1, 0);
    if (inicio.year == inicioMes.year && inicio.month == inicioMes.month && inicio.day == inicioMes.day &&
        fin.year == finMes.year && fin.month == finMes.month && fin.day == finMes.day) {
      return 'mes';
    }
    return null;
  }

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          flex: 3,
          child: Container(
            color: AppTheme.surface,
            child: _buildLeftPanel(),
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

  Widget _buildLeftPanel() {
    if (_isLoadingFerias) {
      return const Center(child: CircularProgressIndicator());
    }
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Padding(
          padding: EdgeInsets.all(16.0),
          child: Text(
            'Ferias',
            style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
          ),
        ),
        Expanded(
          child: ListView.builder(
            itemCount: _ferias.length,
            itemBuilder: (context, index) {
              final feria = _ferias[index];
              final isSelected = _selectedFeriaIds.contains(feria.id);
              return CheckboxListTile(
                title: Text(
                  feria.nombre,
                  style: TextStyle(
                    color: feria.estado == 'ARCHIVADA' ? AppTheme.gris : Colors.white,
                  ),
                ),
                value: isSelected,
                onChanged: (selected) {
                  setState(() {
                    if (selected!) {
                      _selectedFeriaIds.add(feria.id);
                    } else {
                      _selectedFeriaIds.remove(feria.id);
                    }
                  });
                  _cargarResumen();
                },
                secondary: Icon(
                  Icons.store,
                  color: feria.estado == 'ARCHIVADA' ? AppTheme.gris : AppTheme.primary,
                ),
              );
            },
          ),
        ),
      ],
    );
  }

  Widget _buildRightPanel() {
    return Padding(
      padding: const EdgeInsets.all(24.0),
      child: SingleChildScrollView(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            SelectorRango(
              fechaInicio: _fechaInicio,
              fechaFin: _fechaFin,
              onFechaInicioChanged: (fecha) {
                setState(() {
                  _fechaInicio = fecha;
                  _selectedChip = _determinarChip(fecha, _fechaFin!);
                });
                _cargarResumen();
              },
              onFechaFinChanged: (fecha) {
                setState(() {
                  _fechaFin = fecha;
                  _selectedChip = _determinarChip(_fechaInicio!, fecha);
                });
                _cargarResumen();
              },
              selectedChip: _selectedChip,
              onChipSelected: (chip) {
                setState(() => _selectedChip = chip);
              },
            ),
            const SizedBox(height: 16),

            Row(
              children: [
                Expanded(
                  child: ElevatedButton(
                    onPressed: () => _abrirDialogoRegistro(true),
                    style: ElevatedButton.styleFrom(
                      foregroundColor: Colors.white,
                      backgroundColor: AppTheme.primary,
                    ),
                    child: const Text('Registrar ingreso'),
                  ),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: ElevatedButton(
                    onPressed: () => _abrirDialogoRegistro(false),
                    style: ElevatedButton.styleFrom(
                      foregroundColor: Colors.white,
                      backgroundColor: AppTheme.primary,
                    ),
                    child: const Text('Registrar gasto'),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 24),

            if (_cargandoResumen)
              const Center(child: CircularProgressIndicator())
            else if (_resumen == null)
              const Center(child: Text('Seleccione ferias y un período para ver el resumen'))
            else ...[
              _buildResumen(),
              const SizedBox(height: 24),
              _buildDetallesButtons(),
              const SizedBox(height: 16),
              Container(
                constraints: const BoxConstraints(maxHeight: 250),
                child: _buildDetallesList(),
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildResumen() {
    return Column(
      children: [
        _buildResumenFila('Ingresos por puestos', _resumen!.ingresosAutomaticos, Colors.green),
        _buildResumenFila('Ingresos manuales', _resumen!.ingresosManuales, Colors.green),
        _buildResumenFila('Gastos', _resumen!.gastos, Colors.red),
        const Divider(height: 32),
        _buildResumenFila('Resultado neto', _resumen!.resultadoNeto,
            _resumen!.resultadoNeto >= 0 ? Colors.green : Colors.red,
            isTotal: true),
      ],
    );
  }

  Widget _buildResumenFila(String label, double monto, Color color, {bool isTotal = false}) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4.0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: TextStyle(
              fontSize: isTotal ? 18 : 16,
              fontWeight: isTotal ? FontWeight.bold : FontWeight.normal,
            ),
          ),
          Text(
            '\$${monto.toStringAsFixed(2)}',
            style: TextStyle(
              fontSize: isTotal ? 18 : 16,
              fontWeight: isTotal ? FontWeight.bold : FontWeight.normal,
              color: color,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDetallesButtons() {
    return Row(
      children: [
        Expanded(
          child: ElevatedButton(
            onPressed: () => setState(() => _tipoDetalleMostrado = 'ingresos'),
            style: ElevatedButton.styleFrom(
              foregroundColor: _tipoDetalleMostrado == 'ingresos' ? Colors.white : AppTheme.primary,
              backgroundColor: _tipoDetalleMostrado == 'ingresos' ? AppTheme.primary : Colors.transparent,
              side: const BorderSide(color: AppTheme.primary),
            ),
            child: const Text('Ver ingresos'),
          ),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: ElevatedButton(
            onPressed: () => setState(() => _tipoDetalleMostrado = 'gastos'),
            style: ElevatedButton.styleFrom(
              foregroundColor: _tipoDetalleMostrado == 'gastos' ? Colors.white : AppTheme.primary,
              backgroundColor: _tipoDetalleMostrado == 'gastos' ? AppTheme.primary : Colors.transparent,
              side: const BorderSide(color: AppTheme.primary),
            ),
            child: const Text('Ver gastos'),
          ),
        ),
      ],
    );
  }

  Widget _buildDetallesList() {
    List<RegistroFinancieroDetalle> detallesFiltrados;
    if (_tipoDetalleMostrado == 'ingresos') {
      detallesFiltrados = _detalles.where((d) => d.tipo == 'INGRESO').toList();
    } else {
      detallesFiltrados = _detalles.where((d) => d.tipo == 'GASTO').toList();
    }

    if (detallesFiltrados.isEmpty) {
      return const Center(
        child: Padding(
          padding: EdgeInsets.all(16.0),
          child: Text('No hay registros de este tipo en el período seleccionado.'),
        ),
      );
    }

    return ListView.builder(
      shrinkWrap: true,
      physics: const AlwaysScrollableScrollPhysics(),
      itemCount: detallesFiltrados.length,
      itemBuilder: (context, index) {
        final item = detallesFiltrados[index];
        return ListTile(
          title: Text(item.concepto),
          subtitle: Text('${item.feriaNombre} - ${item.tipoPeriodo}'),
          trailing: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                '\$${item.monto.toStringAsFixed(2)}',
                style: TextStyle(
                  color: item.tipo == 'INGRESO' ? Colors.green : Colors.red,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(width: 8),
              IconButton(
                icon: const Icon(Icons.edit, color: AppTheme.primary),
                onPressed: () {
                  // Edición pendiente
                },
              ),
              IconButton(
                icon: const Icon(Icons.delete, color: AppTheme.rojo),
                onPressed: () {
                  // Eliminación pendiente
                },
              ),
            ],
          ),
        );
      },
    );
  }
}