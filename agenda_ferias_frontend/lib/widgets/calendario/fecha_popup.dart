// lib/widgets/calendario/fecha_popup.dart
// Popup que muestra el detalle de un día, obteniendo los datos del backend en el momento.
// Las advertencias de rubro duplicado se pueden ocultar con el botón "Aceptar".
// Al aceptar, se registra globalmente para que no vuelvan a aparecer en la misma sesión.

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../services/api_client.dart';
import '../../theme/app_theme.dart';
import '../../providers/advertencias_provider.dart';
import '../asignaciones/asignacion_dialog.dart';

class FechaPopup extends StatefulWidget {
  final DateTime fecha;

  const FechaPopup({Key? key, required this.fecha}) : super(key: key);

  @override
  _FechaPopupState createState() => _FechaPopupState();
}

class _FechaPopupState extends State<FechaPopup> {
  Map<String, dynamic>? _data;
  bool _cargando = true;
  String? _error;
  // Estado local para advertencias aceptadas en esta instancia del popup
  final Set<int> _advertenciasAceptadasLocales = {};

  @override
  void initState() {
    super.initState();
    _cargarDatos();
  }

  Future<void> _cargarDatos() async {
    setState(() {
      _cargando = true;
      _error = null;
      _advertenciasAceptadasLocales.clear();
    });
    try {
      final fechaStr = widget.fecha.toIso8601String().split('T')[0];
      final response = await ApiClient.get('/calendario/dia?fecha=$fechaStr');
      if (response['success'] == true) {
        setState(() {
          _data = response['data'];
          _cargando = false;
        });
      } else {
        setState(() {
          _error = 'Error al cargar datos';
          _cargando = false;
        });
      }
    } catch (e) {
      setState(() {
        _error = 'Error de conexión: $e';
        _cargando = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Dialog(
      child: Container(
        width: 500,
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              _formatearFecha(widget.fecha),
              style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const Divider(),
            const SizedBox(height: 8),

            if (_cargando)
              const Center(child: CircularProgressIndicator())
            else if (_error != null)
              Center(child: Text(_error!))
            else if (_data == null)
              const Center(child: Text('No se pudieron cargar los datos'))
            else
              _buildContenido(),
          ],
        ),
      ),
    );
  }

  Widget _buildContenido() {
    final ferias = _data!['ferias'] as List? ?? [];

    if (ferias.isEmpty) {
      return const Center(
        child: Text('No hay ferias este día'),
      );
    }

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        ...ferias.asMap().entries.map((entry) {
          final index = entry.key;
          final feria = entry.value;
          return _buildFeriaTile(feria, index);
        }).toList(),
        const SizedBox(height: 16),
        Row(
          mainAxisAlignment: MainAxisAlignment.end,
          children: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Cerrar'),
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildFeriaTile(Map<String, dynamic> feria, int index) {
    final id = feria['id'];
    final nombre = feria['nombre'] ?? 'Sin nombre';
    final total = feria['puestosTotales'] ?? 0;
    final ocupados = feria['puestosOcupados'] ?? 0;
    final libres = feria['puestosLibres'] ?? 0;
    final asignaciones = feria['asignaciones'] as List? ?? [];
    final advertencias = feria['advertenciasRubro'] as List? ?? [];

    String estadoTexto;
    Color estadoColor;
    if (libres > 0) {
      estadoTexto = 'Feria con puestos disponibles';
      estadoColor = AppTheme.verde;
    } else if (ocupados == total && total > 0) {
      estadoTexto = 'Feria llena';
      estadoColor = AppTheme.rojo;
    } else {
      estadoTexto = 'Hay feria este día';
      estadoColor = AppTheme.azul;
    }

    // Verificar si la advertencia ya fue aceptada globalmente
    final advertenciasProvider = Provider.of<AdvertenciasProvider>(context);
    final bool advertenciaAceptadaGlobal = advertenciasProvider.fueAceptada(widget.fecha);

    return Card(
      color: AppTheme.surface,
      margin: const EdgeInsets.symmetric(vertical: 8),
      child: Padding(
        padding: const EdgeInsets.all(12.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Nombre y estado
            Row(
              children: [
                Expanded(
                  child: Text(
                    nombre,
                    style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                  decoration: BoxDecoration(
                    color: estadoColor,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    estadoTexto,
                    style: const TextStyle(color: Colors.black, fontSize: 12),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 8),

            // Resumen de ocupación
            Text('Puestos: $total total, $ocupados ocupados, $libres libres'),
            const SizedBox(height: 8),

            // Advertencias de rubro duplicado (solo si no han sido aceptadas globalmente ni localmente)
            if (advertencias.isNotEmpty && !advertenciaAceptadaGlobal && !_advertenciasAceptadasLocales.contains(index)) ...[
              const SizedBox(height: 8),
              Container(
                padding: const EdgeInsets.all(8),
                decoration: BoxDecoration(
                  color: AppTheme.azul.withOpacity(0.2),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Row(
                      children: [
                        Icon(Icons.info, color: AppTheme.azul, size: 20),
                        SizedBox(width: 4),
                        Text(
                          'Rubros duplicados:',
                          style: TextStyle(fontWeight: FontWeight.bold),
                        ),
                      ],
                    ),
                    const SizedBox(height: 4),
                    ...advertencias.map<Widget>((adv) {
                      final rubro = adv['rubro'] ?? 'Desconocido';
                      final feriantes = adv['feriantes'] as List? ?? [];
                      return Padding(
                        padding: const EdgeInsets.only(left: 16, top: 2),
                        child: Text(
                          '• $rubro: ${feriantes.join(', ')}',
                          style: const TextStyle(fontSize: 12),
                        ),
                      );
                    }).toList(),
                    const SizedBox(height: 4),
                    TextButton(
                      onPressed: () {
                        // Registrar en el provider global
                        advertenciasProvider.aceptar(widget.fecha);
                        // También ocultar localmente para esta instancia
                        setState(() {
                          _advertenciasAceptadasLocales.add(index);
                        });
                      },
                      child: const Text('Aceptar / Entendido'),
                    ),
                  ],
                ),
              ),
            ],

            const SizedBox(height: 8),

            // Acciones
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(
                  onPressed: () {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text('Ver detalle de $nombre (función pendiente)'),
                        duration: const Duration(seconds: 2),
                      ),
                    );
                  },
                  child: const Text('Ver detalle'),
                ),
                const SizedBox(width: 8),
                if (libres > 0)
                  ElevatedButton(
                    onPressed: () {
                      _abrirAsignacion(context, id, nombre);
                    },
                    child: const Text('Nueva asignación'),
                  ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  void _abrirAsignacion(BuildContext context, int feriaId, String feriaNombre) {
    showDialog(
      context: context,
      builder: (_) => AsignacionDialog(
        feriaIdInicial: feriaId,
      ),
    ).then((result) {
      if (result == true) {
        _cargarDatos(); // Recargar popup
      }
    });
  }

  String _formatearFecha(DateTime fecha) {
    const dias = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
    const meses = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'];
    return '${dias[fecha.weekday % 7]} ${fecha.day} de ${meses[fecha.month - 1]} de ${fecha.year}';
  }
}