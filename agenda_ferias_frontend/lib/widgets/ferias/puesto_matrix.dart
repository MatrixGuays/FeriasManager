// lib/widgets/ferias/puesto_matrix.dart
// Matriz de puestos. Al hacer clic en un puesto libre, abre el diálogo de asignación.
// Al hacer clic en un puesto ocupado, muestra un diálogo con el nombre del feriante y opción de cancelar.

import 'package:flutter/material.dart';
import '../../models/puesto_estado.dart';
import '../../theme/app_theme.dart';

class PuestoMatrix extends StatelessWidget {
  final List<PuestoEstado> puestos;
  final Function(int numero)? onPuestoTap;          // Para puestos libres
  final Function(int asignacionId, String feriante)? onPuestoOcupadoTap; // Para ocupados

  const PuestoMatrix({
    Key? key,
    required this.puestos,
    this.onPuestoTap,
    this.onPuestoOcupadoTap,
  }) : super(key: key);

  @override
  Widget build(BuildContext context) {
    // Agrupar por categoría
    Map<String, List<PuestoEstado>> porCategoria = {};
    for (var p in puestos) {
      porCategoria.putIfAbsent(p.categoria, () => []).add(p);
    }
    final categorias = porCategoria.keys.toList()..sort();

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: categorias.map((categoria) {
        final puestosCat = porCategoria[categoria]!;
        const int columnas = 5;
        return Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 8.0),
              child: Text(
                'Categoría $categoria',
                style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
              ),
            ),
            GridView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: columnas,
                crossAxisSpacing: 8,
                mainAxisSpacing: 8,
                childAspectRatio: 1.5,
              ),
              itemCount: puestosCat.length,
              itemBuilder: (context, index) {
                final puesto = puestosCat[index];
                return GestureDetector(
                  onTap: () {
                    if (puesto.ocupado) {
                      // Si está ocupado, mostrar diálogo con información
                      _mostrarDialogoOcupado(context, puesto);
                    } else {
                      // Si está libre, llamar al callback de asignación
                      if (onPuestoTap != null) {
                        onPuestoTap!(puesto.numero);
                      }
                    }
                  },
                  child: Container(
                    decoration: BoxDecoration(
                      color: puesto.ocupado ? AppTheme.rojo : AppTheme.verde,
                      borderRadius: BorderRadius.circular(4),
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
        );
      }).toList(),
    );
  }

  void _mostrarDialogoOcupado(BuildContext context, PuestoEstado puesto) {
    showDialog(
      context: context,
      builder: (_) => AlertDialog(
        title: Text('Puesto ${puesto.categoria}${puesto.numero}'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text('Este puesto está ocupado por:'),
            const SizedBox(height: 8),
            Text(
              puesto.ferianteNombre ?? 'Feriante desconocido',
              style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cerrar'),
          ),
          if (puesto.asignacionId != null)
            ElevatedButton(
              onPressed: () {
                Navigator.pop(context); // cerrar diálogo
                if (onPuestoOcupadoTap != null) {
                  onPuestoOcupadoTap!(puesto.asignacionId!, puesto.ferianteNombre ?? '');
                }
              },
              style: ElevatedButton.styleFrom(backgroundColor: AppTheme.rojo),
              child: const Text('Cancelar asignación'),
            ),
        ],
      ),
    );
  }
}