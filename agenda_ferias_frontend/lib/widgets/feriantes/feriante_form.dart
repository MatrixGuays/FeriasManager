// lib/widgets/feriantes/feriante_form.dart
// Formulario para crear/editar un feriante.
import 'package:flutter/material.dart';
import '../../models/feriante.dart';

class FerianteForm extends StatefulWidget {
  final FerianteDetalle? feriante;
  final Function(Map<String, dynamic> data) onGuardar;
  final VoidCallback? onCancelar;

  const FerianteForm({Key? key, this.feriante, required this.onGuardar, this.onCancelar}) : super(key: key);

  @override
  _FerianteFormState createState() => _FerianteFormState();
}

class _FerianteFormState extends State<FerianteForm> {
  final _nombreController = TextEditingController();
  final _apellidoController = TextEditingController();
  final _telefonoController = TextEditingController();
  final _rubroController = TextEditingController();

  @override
  void initState() {
    super.initState();
    if (widget.feriante != null) {
      _nombreController.text = widget.feriante!.nombre;
      _apellidoController.text = widget.feriante!.apellido;
      _telefonoController.text = widget.feriante!.telefono;
      _rubroController.text = widget.feriante!.rubro;
    }
  }

  @override
  void dispose() {
    _nombreController.dispose();
    _apellidoController.dispose();
    _telefonoController.dispose();
    _rubroController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(24.0),
      child: Form(
        child: ListView(
          children: [
            Text(widget.feriante == null ? 'Crear nuevo feriante' : 'Editar feriante',
                style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),

            TextFormField(
              controller: _nombreController,
              decoration: const InputDecoration(labelText: 'Nombre'),
              validator: (v) => v!.isEmpty ? 'Obligatorio' : null,
            ),
            const SizedBox(height: 12),

            TextFormField(
              controller: _apellidoController,
              decoration: const InputDecoration(labelText: 'Apellido'),
              validator: (v) => v!.isEmpty ? 'Obligatorio' : null,
            ),
            const SizedBox(height: 12),

            TextFormField(
              controller: _telefonoController,
              decoration: const InputDecoration(labelText: 'Teléfono'),
              keyboardType: TextInputType.phone,
              validator: (v) {
                if (v!.isEmpty) return 'Obligatorio';
                if (!RegExp(r'^[0-9]+$').hasMatch(v)) return 'Solo números';
                return null;
              },
            ),
            const SizedBox(height: 12),

            TextFormField(
              controller: _rubroController,
              decoration: const InputDecoration(labelText: 'Rubro', hintText: 'Ej: Alimentos, Artesanías'),
              validator: (v) => v!.isEmpty ? 'Obligatorio' : null,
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
    if (_apellidoController.text.trim().isEmpty) {
      _mostrarError('El apellido es obligatorio');
      return;
    }
    final telefono = _telefonoController.text.trim();
    if (telefono.isEmpty) {
      _mostrarError('El teléfono es obligatorio');
      return;
    }
    if (!RegExp(r'^[0-9]+$').hasMatch(telefono)) {
      _mostrarError('El teléfono solo debe contener números');
      return;
    }
    if (_rubroController.text.trim().isEmpty) {
      _mostrarError('El rubro es obligatorio');
      return;
    }

    widget.onGuardar({
      'nombre': _nombreController.text.trim(),
      'apellido': _apellidoController.text.trim(),
      'telefono': telefono,
      'rubro': _rubroController.text.trim(),
    });
  }

  void _mostrarError(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }
}