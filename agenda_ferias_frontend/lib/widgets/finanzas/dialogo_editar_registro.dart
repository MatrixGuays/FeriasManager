// lib/widgets/finanzas/dialogo_editar_registro.dart
// Diálogo para editar un registro financiero (concepto, monto, período, fechas).
import 'package:flutter/material.dart';
import '../../services/api_client.dart';
import '../../models/registro_financiero_detalle.dart';
import '../../theme/app_theme.dart';
import '../../utils/snackbar_helper.dart';

class DialogoEditarRegistro extends StatefulWidget {
  final RegistroFinancieroDetalle registro;
  final VoidCallback onActualizado;

  const DialogoEditarRegistro({Key? key, required this.registro, required this.onActualizado}) : super(key: key);

  @override
  _DialogoEditarRegistroState createState() => _DialogoEditarRegistroState();
}

class _DialogoEditarRegistroState extends State<DialogoEditarRegistro> {
  late TextEditingController _conceptoController;
  late TextEditingController _montoController;
  late String _tipoPeriodo;
  late DateTime? _fechaInicio;
  late DateTime? _fechaFin;

  @override
  void initState() {
    super.initState();
    _conceptoController = TextEditingController(text: widget.registro.concepto);
    _montoController = TextEditingController(text: widget.registro.monto.toString());
    _tipoPeriodo = widget.registro.tipoPeriodo;
    _fechaInicio = DateTime.parse(widget.registro.fechaInicio);
    _fechaFin = widget.registro.fechaFin != null ? DateTime.parse(widget.registro.fechaFin!) : null;
  }

  @override
  void dispose() {
    _conceptoController.dispose();
    _montoController.dispose();
    super.dispose();
  }

  Future<void> _guardar() async {
    final concepto = _conceptoController.text.trim();
    if (concepto.isEmpty) { showError(context, 'El concepto no puede estar vacío'); return; }
    final monto = double.tryParse(_montoController.text.trim());
    if (monto == null || monto <= 0) { showError(context, 'Ingrese un monto válido'); return; }
    if (_fechaInicio == null) { showError(context, 'Seleccione una fecha de inicio'); return; }

    final data = {
      'concepto': concepto,
      'monto': monto,
      'tipoPeriodo': _tipoPeriodo,
      'fechaInicio': _fechaInicio!.toIso8601String().split('T')[0],
      'fechaFin': _fechaFin?.toIso8601String().split('T')[0],
    };

    try {
      final response = await ApiClient.put('/finanzas/registros/${widget.registro.id}', data);
      if (response['success'] == true) {
        Navigator.pop(context);
        widget.onActualizado();
        showSuccess(context, 'Registro actualizado');
      }
    } catch (e) {
      showError(context, 'Error al actualizar: $e');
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
            Text('Editar ${widget.registro.tipo == 'INGRESO' ? 'ingreso' : 'gasto'}', style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
            const Divider(),
            const SizedBox(height: 16),

            TextField(controller: _conceptoController, decoration: const InputDecoration(labelText: 'Concepto', border: OutlineInputBorder())),
            const SizedBox(height: 12),

            TextField(controller: _montoController, decoration: const InputDecoration(labelText: 'Monto', border: OutlineInputBorder()), keyboardType: TextInputType.number),
            const SizedBox(height: 12),

            DropdownButtonFormField<String>(
              initialValue: _tipoPeriodo,
              decoration: const InputDecoration(labelText: 'Período', border: OutlineInputBorder()),
              items: const [
                DropdownMenuItem(value: 'DIARIO', child: Text('Diario')),
                DropdownMenuItem(value: 'SEMANAL', child: Text('Semanal')),
                DropdownMenuItem(value: 'MENSUAL', child: Text('Mensual')),
              ],
              onChanged: (v) => setState(() => _tipoPeriodo = v!),
            ),
            const SizedBox(height: 12),

            InkWell(
              onTap: () async {
                final picked = await showDatePicker(
                  context: context,
                  initialDate: _fechaInicio ?? DateTime.now(),
                  firstDate: DateTime(2020),
                  lastDate: DateTime(2030),
                  locale: const Locale('es'),
                );
                if (picked != null) setState(() => _fechaInicio = picked);
              },
              child: InputDecorator(
                decoration: const InputDecoration(labelText: 'Fecha de inicio', border: OutlineInputBorder()),
                child: Text(_fechaInicio == null ? 'No seleccionado' : '${_fechaInicio!.day}/${_fechaInicio!.month}/${_fechaInicio!.year}'),
              ),
            ),
            const SizedBox(height: 12),

            if (_tipoPeriodo != 'DIARIO')
              InkWell(
                onTap: () async {
                  final picked = await showDatePicker(
                    context: context,
                    initialDate: _fechaFin ?? DateTime.now(),
                    firstDate: DateTime(2020),
                    lastDate: DateTime(2030),
                    locale: const Locale('es'),
                  );
                  if (picked != null) setState(() => _fechaFin = picked);
                },
                child: InputDecorator(
                  decoration: const InputDecoration(labelText: 'Fecha fin (opcional)', border: OutlineInputBorder()),
                  child: Text(_fechaFin == null ? 'No definido' : '${_fechaFin!.day}/${_fechaFin!.month}/${_fechaFin!.year}'),
                ),
              ),
            const SizedBox(height: 24),

            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(onPressed: () => Navigator.pop(context), child: const Text('Cancelar')),
                const SizedBox(width: 16),
                ElevatedButton(onPressed: _guardar, style: ElevatedButton.styleFrom(foregroundColor: Colors.white, backgroundColor: AppTheme.primary), child: const Text('Guardar')),
              ],
            ),
          ],
        ),
      ),
    );
  }
}