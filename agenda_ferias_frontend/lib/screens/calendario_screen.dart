// lib/screens/calendario_screen.dart
// Pantalla del módulo Calendario. Escucha el RestauracionProvider para recargar cuando se crea, archiva o restaura una feria.

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/api_client.dart';
import '../theme/app_theme.dart';
import '../utils/snackbar_helper.dart';
import '../widgets/calendario/fecha_popup.dart';
import '../providers/advertencias_provider.dart';
import '../providers/restauracion_provider.dart'; // 👈 NUEVO

class CalendarioScreen extends StatefulWidget {
  const CalendarioScreen({super.key});

  @override
  _CalendarioScreenState createState() => _CalendarioScreenState();
}

class _CalendarioScreenState extends State<CalendarioScreen> {
  int _anio = DateTime.now().year;
  int _mes = DateTime.now().month;

  final List<String> _meses = [
    'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
    'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
  ];

  Map<String, dynamic>? _calendarioData;
  bool _cargando = false;

  int _ultimoContador = 0; // Para detectar cambios en el provider

  @override
  void initState() {
    super.initState();
    _cargarCalendario();
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final restauracionProvider = Provider.of<RestauracionProvider>(context);
    if (restauracionProvider.contador != _ultimoContador) {
      _ultimoContador = restauracionProvider.contador;
      _cargarCalendario(); // Recargar cuando haya cambios
    }
  }

  Future<void> _cargarCalendario() async {
    setState(() => _cargando = true);
    try {
      final response = await ApiClient.get('/calendario?anio=$_anio&mes=$_mes');
      if (response['success'] == true) {
        setState(() {
          _calendarioData = response['data'];
          _cargando = false;
        });
      } else {
        throw Exception('Respuesta inválida');
      }
    } catch (e) {
      setState(() => _cargando = false);
      showError(context, 'Error al cargar calendario: $e');
    }
  }

  void _cambiarAnio(int delta) {
    setState(() {
      _anio += delta;
    });
    _cargarCalendario();
  }

  void _seleccionarMes(int index) {
    setState(() {
      _mes = index + 1;
    });
    _cargarCalendario();
  }

  Future<void> _irAFecha() async {
    final DateTime? fechaSeleccionada = await showDatePicker(
      context: context,
      initialDate: DateTime(_anio, _mes, 1),
      firstDate: DateTime(2020),
      lastDate: DateTime(2030),
      locale: const Locale('es'),
    );
    if (fechaSeleccionada != null) {
      setState(() {
        _anio = fechaSeleccionada.year;
        _mes = fechaSeleccionada.month;
      });
      _cargarCalendario();
    }
  }

  void _abrirPopup(DateTime fecha) {
    showDialog(
      context: context,
      builder: (_) => FechaPopup(fecha: fecha),
    );
  }

  bool _esFechaActual(DateTime fecha) {
    final hoy = DateTime.now();
    return fecha.year == hoy.year && fecha.month == hoy.month && fecha.day == hoy.day;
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
    return Padding(
      padding: const EdgeInsets.all(16.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              IconButton(
                icon: const Icon(Icons.chevron_left),
                onPressed: () => _cambiarAnio(-1),
              ),
              Text(
                '$_anio',
                style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
              ),
              IconButton(
                icon: const Icon(Icons.chevron_right),
                onPressed: () => _cambiarAnio(1),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: ElevatedButton(
                  onPressed: () {
                    final hoy = DateTime.now();
                    setState(() {
                      _anio = hoy.year;
                      _mes = hoy.month;
                    });
                    _cargarCalendario();
                  },
                  child: const Text('Hoy'),
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: ElevatedButton(
                  onPressed: _irAFecha,
                  child: const Text('Ir a fecha'),
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: GridView.builder(
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 2,
                crossAxisSpacing: 8,
                mainAxisSpacing: 8,
                childAspectRatio: 2.5,
              ),
              itemCount: _meses.length,
              itemBuilder: (context, index) {
                final int mesNum = index + 1;
                final bool esSeleccionado = mesNum == _mes;
                return GestureDetector(
                  onTap: () => _seleccionarMes(index),
                  child: Container(
                    decoration: BoxDecoration(
                      color: esSeleccionado ? AppTheme.primary : Colors.transparent,
                      borderRadius: BorderRadius.circular(20),
                      border: Border.all(color: AppTheme.primary),
                    ),
                    child: Center(
                      child: Text(
                        _meses[index],
                        style: TextStyle(
                          color: esSeleccionado ? Colors.black : AppTheme.primary,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildRightPanel() {
    if (_cargando) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_calendarioData == null) {
      return const Center(child: Text('No se pudo cargar el calendario'));
    }

    final primerDia = DateTime(_anio, _mes, 1);
    final diasEnMes = DateTime(_anio, _mes + 1, 0).day;
    int primerDiaSemana = primerDia.weekday % 7;

    final hoy = DateTime.now();
    final bool esMismoMes = hoy.year == _anio && hoy.month == _mes;

    return Column(
      children: [
        const Padding(
          padding: EdgeInsets.symmetric(vertical: 8.0),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceAround,
            children: [
              Text('Dom', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Lun', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Mar', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Mié', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Jue', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Vie', style: TextStyle(fontWeight: FontWeight.bold)),
              Text('Sáb', style: TextStyle(fontWeight: FontWeight.bold)),
            ],
          ),
        ),
        Expanded(
          child: GridView.builder(
            padding: const EdgeInsets.all(8.0),
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 7,
              crossAxisSpacing: 4,
              mainAxisSpacing: 4,
              childAspectRatio: 1,
            ),
            itemCount: 42,
            itemBuilder: (context, index) {
              int diaNum = index - primerDiaSemana + 1;
              if (diaNum < 1 || diaNum > diasEnMes) {
                return Container();
              }

              final fecha = DateTime(_anio, _mes, diaNum);
              final fechaStr = fecha.toIso8601String().split('T')[0];
              final estado = _calendarioData![fechaStr];
              if (estado == null) return Container();

              // Color base
              Color colorBase;
              if (!estado['hayFeria']) {
                colorBase = AppTheme.gris;
              } else if (estado['puestosLibres'] > 0) {
                colorBase = AppTheme.verde;
              } else {
                colorBase = AppTheme.rojo;
              }

              // Verificar si la advertencia fue aceptada
              final advertenciasProvider = Provider.of<AdvertenciasProvider>(context, listen: false);
              bool mostrarAdvertencia = estado['hayAdvertenciasRubro'] == true && !advertenciasProvider.fueAceptada(fecha);

              return GestureDetector(
                onTap: () => _abrirPopup(fecha),
                child: Stack(
                  children: [
                    Container(
                      decoration: BoxDecoration(
                        color: colorBase,
                        borderRadius: BorderRadius.circular(8),
                        border: _esFechaActual(fecha) ? Border.all(color: AppTheme.primary, width: 2) : null,
                      ),
                      child: Center(
                        child: Text(
                          '$diaNum',
                          style: const TextStyle(color: Colors.black, fontWeight: FontWeight.bold),
                        ),
                      ),
                    ),
                    if (mostrarAdvertencia)
                      Positioned(
                        top: 2,
                        right: 2,
                        child: Icon(
                          Icons.warning,
                          color: Colors.blue[800],
                          size: 28,
                        ),
                      ),
                  ],
                ),
              );
            },
          ),
        ),
      ],
    );
  }
}