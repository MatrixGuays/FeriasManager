// lib/widgets/finanzas/selector_rango.dart
// Widget para seleccionar rango de fechas con chips predefinidos (día, semana, mes) y selectores manuales.
import 'package:flutter/material.dart';

class SelectorRango extends StatelessWidget {
  final DateTime? fechaInicio;
  final DateTime? fechaFin;
  final ValueChanged<DateTime> onFechaInicioChanged;
  final ValueChanged<DateTime> onFechaFinChanged;
  final String? selectedChip;
  final ValueChanged<String> onChipSelected;

  const SelectorRango({
    Key? key,
    required this.fechaInicio,
    required this.fechaFin,
    required this.onFechaInicioChanged,
    required this.onFechaFinChanged,
    required this.selectedChip,
    required this.onChipSelected,
  }) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text('Período:', style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8),
        Wrap(
          spacing: 8,
          children: [
            ChoiceChip(
              label: const Text('Día'),
              selected: selectedChip == 'dia',
              onSelected: (sel) {
                if (sel) {
                  onChipSelected('dia');
                  final hoy = DateTime.now();
                  onFechaInicioChanged(hoy);
                  onFechaFinChanged(hoy);
                }
              },
            ),
            ChoiceChip(
              label: const Text('Semana'),
              selected: selectedChip == 'semana',
              onSelected: (sel) {
                if (sel) {
                  onChipSelected('semana');
                  final hoy = DateTime.now();
                  final inicio = hoy.subtract(Duration(days: hoy.weekday - 1));
                  final fin = inicio.add(const Duration(days: 6));
                  onFechaInicioChanged(inicio);
                  onFechaFinChanged(fin);
                }
              },
            ),
            ChoiceChip(
              label: const Text('Mes'),
              selected: selectedChip == 'mes',
              onSelected: (sel) {
                if (sel) {
                  onChipSelected('mes');
                  final hoy = DateTime.now();
                  final inicio = DateTime(hoy.year, hoy.month, 1);
                  final fin = DateTime(hoy.year, hoy.month + 1, 0);
                  onFechaInicioChanged(inicio);
                  onFechaFinChanged(fin);
                }
              },
            ),
          ],
        ),
        const SizedBox(height: 16),
        Row(
          children: [
            Expanded(
              child: InkWell(
                onTap: () async {
                  final picked = await showDatePicker(
                    context: context,
                    initialDate: fechaInicio ?? DateTime.now(),
                    firstDate: DateTime(2020),
                    lastDate: DateTime(2030),
                    locale: const Locale('es'),
                  );
                  if (picked != null) {
                    onFechaInicioChanged(picked);
                    onChipSelected('');
                  }
                },
                child: InputDecorator(
                  decoration: const InputDecoration(labelText: 'Elija desde cuando', border: OutlineInputBorder()),
                  child: Text(fechaInicio == null ? 'No seleccionado' : '${fechaInicio!.day}/${fechaInicio!.month}/${fechaInicio!.year}'),
                ),
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: InkWell(
                onTap: () async {
                  final picked = await showDatePicker(
                    context: context,
                    initialDate: fechaFin ?? DateTime.now(),
                    firstDate: DateTime(2020),
                    lastDate: DateTime(2030),
                    locale: const Locale('es'),
                  );
                  if (picked != null) {
                    onFechaFinChanged(picked);
                    onChipSelected('');
                  }
                },
                child: InputDecorator(
                  decoration: const InputDecoration(labelText: 'Elija hasta cuando', border: OutlineInputBorder()),
                  child: Text(fechaFin == null ? 'No seleccionado' : '${fechaFin!.day}/${fechaFin!.month}/${fechaFin!.year}'),
                ),
              ),
            ),
          ],
        ),
      ],
    );
  }
}