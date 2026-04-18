// lib/widgets/ferias/feria_form.dart
// Formulario para crear o editar una feria. Incluye validaciones.
import 'package:flutter/material.dart';
import '../../models/feria.dart';
import '../../theme/app_theme.dart';

class FeriaForm extends StatefulWidget {
  final FeriaDetalle? feria;
  final Function(Map<String, dynamic> data) onGuardar;
  final VoidCallback? onCancelar;

  const FeriaForm({Key? key, this.feria, required this.onGuardar, this.onCancelar}) : super(key: key);

  @override
  _FeriaFormState createState() => _FeriaFormState();
}

class _FeriaFormState extends State<FeriaForm> {
  final _nombreController = TextEditingController();
  final _totalPuestosController = TextEditingController(text: '1');
  List<Map<String, dynamic>> _categorias = [];
  Set<String> _diasSeleccionados = {};
  final List<String> _diasSemana = [
    'DOMINGO', 'LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO'
  ];

  @override
  void initState() {
    super.initState();
    if (widget.feria != null) {
      _nombreController.text = widget.feria!.nombre;
      _diasSeleccionados = Set.from(widget.feria!.diasFuncionamiento);
      final config = widget.feria!.configuraciones.last;
      _totalPuestosController.text = config.totalPuestos.toString();
      _categorias = config.categorias.map((cat) {
        return {
          'nombre': cat.nombre,
          'puestos': TextEditingController(text: cat.puestosAsignados.toString()),
          'precio': TextEditingController(text: cat.precio.toString()),
        };
      }).toList();
    } else {
      _categorias = [{
        'nombre': 'A',
        'puestos': TextEditingController(text: '1'),
        'precio': TextEditingController(),
      }];
    }
  }

  @override
  void dispose() {
    _nombreController.dispose();
    _totalPuestosController.dispose();
    for (var cat in _categorias) {
      cat['puestos'].dispose();
      cat['precio'].dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(24.0),
      child: Form(
        child: ListView(
          children: [
            Text(widget.feria == null ? 'Crear nueva feria' : 'Editar feria',
                style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),

            TextFormField(
              controller: _nombreController,
              decoration: const InputDecoration(labelText: 'Nombre de la feria'),
            ),
            const SizedBox(height: 16),

            const Text('Días de funcionamiento:'),
            Wrap(
              children: _diasSemana.map((dia) {
                return Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Checkbox(
                      value: _diasSeleccionados.contains(dia),
                      onChanged: (checked) {
                        setState(() {
                          if (checked!) {
                            _diasSeleccionados.add(dia);
                          } else {
                            _diasSeleccionados.remove(dia);
                          }
                        });
                      },
                    ),
                    Text(dia),
                  ],
                );
              }).toList(),
            ),
            const SizedBox(height: 16),

            TextFormField(
              controller: _totalPuestosController,
              decoration: const InputDecoration(labelText: 'Total de puestos (1-50)'),
              keyboardType: TextInputType.number,
            ),
            const SizedBox(height: 16),

            const Text('Categorías:'),
            ..._categorias.asMap().entries.map((entry) {
              int idx = entry.key;
              var cat = entry.value;
              return Padding(
                padding: const EdgeInsets.symmetric(vertical: 8.0),
                child: Row(
                  children: [
                    Expanded(flex: 2, child: Text('Categoría ${cat['nombre']}')),
                    Expanded(
                      flex: 3,
                      child: TextFormField(
                        controller: cat['puestos'],
                        decoration: const InputDecoration(labelText: 'Puestos'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                    Expanded(
                      flex: 3,
                      child: TextFormField(
                        controller: cat['precio'],
                        decoration: const InputDecoration(labelText: 'Precio'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                    if (_categorias.length > 1)
                      IconButton(
                        icon: const Icon(Icons.delete, color: AppTheme.rojo),
                        onPressed: () => setState(() => _categorias.removeAt(idx)),
                      ),
                  ],
                ),
              );
            }).toList(),

            TextButton(
              onPressed: _categorias.length < 10
                  ? () {
                      setState(() {
                        _categorias.add({
                          'nombre': String.fromCharCode(65 + _categorias.length),
                          'puestos': TextEditingController(text: '1'),
                          'precio': TextEditingController(),
                        });
                      });
                    }
                  : null,
              child: const Text('+ Agregar categoría'),
            ),
            const SizedBox(height: 24),

            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                TextButton(
                  onPressed: widget.onCancelar ?? () => Navigator.pop(context),
                  child: const Text('Cancelar'),
                ),
                const SizedBox(width: 16),
                ElevatedButton(onPressed: _guardar, child: const Text('Guardar')),
              ],
            ),
          ],
        ),
      ),
    );
  }

  void _guardar() {
    if (_nombreController.text.trim().isEmpty) {
      _mostrarError('El nombre es obligatorio');
      return;
    }
    if (_diasSeleccionados.isEmpty) {
      _mostrarError('Debe seleccionar al menos un día');
      return;
    }
    final totalPuestos = int.tryParse(_totalPuestosController.text);
    if (totalPuestos == null || totalPuestos < 1 || totalPuestos > 50) {
      _mostrarError('Total de puestos debe ser un número entre 1 y 50');
      return;
    }

    List<Map<String, dynamic>> categorias = [];
    int sumaPuestos = 0;
    for (var cat in _categorias) {
      final nombre = cat['nombre'];
      final puestos = int.tryParse(cat['puestos'].text);
      final precio = double.tryParse(cat['precio'].text);
      if (puestos == null || puestos < 1) {
        _mostrarError('Categoría $nombre: puestos inválidos');
        return;
      }
      if (precio == null || precio < 0) {
        _mostrarError('Categoría $nombre: precio inválido');
        return;
      }
      sumaPuestos += puestos;
      categorias.add({'nombre': nombre, 'puestos': puestos, 'precio': precio});
    }

    if (sumaPuestos != totalPuestos) {
      _mostrarError('La suma de puestos ($sumaPuestos) no coincide con el total ($totalPuestos)');
      return;
    }

    widget.onGuardar({
      'nombre': _nombreController.text.trim(),
      'diasFuncionamiento': _diasSeleccionados.toList(),
      'totalPuestos': totalPuestos,
      'categorias': categorias,
    });
  }

  void _mostrarError(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }
}