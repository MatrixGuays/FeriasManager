// lib/widgets/finanzas/dialogo_registro.dart
// Diálogo para registrar un ingreso o gasto manual. Incluye período ÚNICO.

import 'package:flutter/material.dart';
import '../../services/api_client.dart';
import '../../theme/app_theme.dart';
import '../../utils/snackbar_helper.dart';

class DialogoRegistro extends StatefulWidget {
  final String tipo; // 'ingreso' o 'gasto'
  final int feriaId;
  final String feriaNombre;
  final VoidCallback onRegistrado;

  const DialogoRegistro({
    Key? key,
    required this.tipo,
    required this.feriaId,
    required this.feriaNombre,
    required this.onRegistrado,
  }) : super(key: key);

  @override
  _DialogoRegistroState createState() => _DialogoRegistroState();
}

class _DialogoRegistroState extends State<DialogoRegistro> {
  final _conceptoController = TextEditingController();
  final _montoController = TextEditingController();
  String _tipoPeriodo = 'UNICO'; // Por defecto ÚNICO
  DateTime? _fechaInicio;
  DateTime? _fechaFin;

  @override
  void initState() {
    super.initState();
    _fechaInicio = DateTime.now();
  }

  @override
  void dispose() {
    _conceptoController.dispose();
    _montoController.dispose();
    super.dispose();
  }

  Future<void> _guardar() async {
    // Validaciones
    if (_conceptoController.text.trim().isEmpty) {
      showError(context, 'El concepto es obligatorio');
      return;
    }
    final monto = double.tryParse(_montoController.text.trim());
    if (monto == null || monto <= 0) {
      showError(context, 'Ingrese un monto válido');
      return;
    }
    if (_fechaInicio == null) {
      showError(context, 'Seleccione una fecha');
      return;
    }

    // Construir datos
    final data = {
      'feriaId': widget.feriaId,
      'tipo': widget.tipo == 'ingreso' ? 'INGRESO' : 'GASTO',
      'concepto': _conceptoController.text.trim(),
      'monto': monto,
      'tipoPeriodo': _tipoPeriodo,
      'fechaInicio': _fechaInicio!.toIso8601String().split('T')[0],
      'fechaFin': _tipoPeriodo == 'UNICO' 
          ? _fechaInicio!.toIso8601String().split('T')[0] 
          : _fechaFin?.toIso8601String().split('T')[0],
    };

    try {
      final response = await ApiClient.post(
        widget.tipo == 'ingreso' ? '/finanzas/ingresos' : '/finanzas/gastos',
        data,
      );
      if (response['success'] == true) {
        Navigator.pop(context);
        widget.onRegistrado();
        showSuccess(context, 'Registro exitoso');
      }
    } catch (e) {
      showError(context, 'Error al registrar: $e');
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
              'Registrar ${widget.tipo}',
              style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
            ),
            const Divider(),
            const SizedBox(height: 16),

            // Feria (informativa)
            Text('Feria: ${widget.feriaNombre}'),
            const SizedBox(height: 16),

            // Concepto
            TextField(
              controller: _conceptoController,
              decoration: const InputDecoration(
                labelText: 'Concepto',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 12),

            // Monto
            TextField(
              controller: _montoController,
              decoration: const InputDecoration(
                labelText: 'Monto',
                border: OutlineInputBorder(),
              ),
              keyboardType: TextInputType.number,
            ),
            const SizedBox(height: 12),

            // Tipo de período
            DropdownButtonFormField<String>(
              initialValue: _tipoPeriodo,
              decoration: const InputDecoration(
                labelText: 'Período',
                border: OutlineInputBorder(),
              ),
              items: const [
                DropdownMenuItem(value: 'UNICO', child: Text('Único (solo esta fecha)')),
                DropdownMenuItem(value: 'DIARIO', child: Text('Diario (repetir cada día)')),
                DropdownMenuItem(value: 'SEMANAL', child: Text('Semanal')),
                DropdownMenuItem(value: 'MENSUAL', child: Text('Mensual')),
              ],
              onChanged: (value) {
                setState(() {
                  _tipoPeriodo = value!;
                  if (value == 'UNICO') {
                    _fechaFin = null;
                  }
                });
              },
            ),
            const SizedBox(height: 12),

            // Fecha de inicio (obligatoria)
            InkWell(
              onTap: () async {
                DateTime? picked = await showDatePicker(
                  context: context,
                  initialDate: _fechaInicio ?? DateTime.now(),
                  firstDate: DateTime(2020),
                  lastDate: DateTime(2030),
                  locale: const Locale('es'),
                );
                if (picked != null) {
                  setState(() {
                    _fechaInicio = picked;
                  });
                }
              },
              child: InputDecorator(
                decoration: const InputDecoration(
                  labelText: 'Fecha',
                  border: OutlineInputBorder(),
                ),
                child: Text(
                  _fechaInicio == null
                      ? 'No seleccionado'
                      : '${_fechaInicio!.day}/${_fechaInicio!.month}/${_fechaInicio!.year}',
                ),
              ),
            ),
            const SizedBox(height: 12),

            // Fecha fin (solo para períodos no únicos y no diarios? En diario también se puede repetir hasta fecha fin)
            if (_tipoPeriodo != 'UNICO')
              InkWell(
                onTap: () async {
                  DateTime? picked = await showDatePicker(
                    context: context,
                    initialDate: _fechaFin ?? DateTime.now(),
                    firstDate: DateTime(2020),
                    lastDate: DateTime(2030),
                    locale: const Locale('es'),
                  );
                  if (picked != null) {
                    setState(() {
                      _fechaFin = picked;
                    });
                  }
                },
                child: InputDecorator(
                  decoration: const InputDecoration(
                    labelText: 'Fecha fin (opcional, si no se indica es indefinido)',
                    border: OutlineInputBorder(),
                  ),
                  child: Text(
                    _fechaFin == null
                        ? 'No definido (indefinido)'
                        : '${_fechaFin!.day}/${_fechaFin!.month}/${_fechaFin!.year}',
                  ),
                ),
              ),
            const SizedBox(height: 24),

            // Botones
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  child: const Text('Cancelar'),
                ),
                const SizedBox(width: 16),
                ElevatedButton(
                  onPressed: _guardar,
                  style: ElevatedButton.styleFrom(
                    foregroundColor: Colors.white,
                    backgroundColor: AppTheme.primary,
                  ),
                  child: const Text('Guardar'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}