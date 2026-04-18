// Archivo: lib/screens/ferias_screen.dart
import 'package:flutter/material.dart';
import '../services/api_client.dart';
import '../widgets/layout/main_layout.dart'; // Para volver a usar el layout

class FeriasScreen extends StatefulWidget {
  @override
  _FeriasScreenState createState() => _FeriasScreenState();
}

class _FeriasScreenState extends State<FeriasScreen> {
  List<dynamic> _ferias = [];
  bool _isLoading = true;

  @override
  void initState() {
    super.initState();
    _cargarFerias();
  }

  // Obtener la lista de ferias desde el backend
  Future<void> _cargarFerias() async {
    try {
      final response = await ApiClient.get('/ferias');
      setState(() {
        _ferias = response['data'] ?? [];
        _isLoading = false;
      });
    } catch (e) {
      setState(() => _isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error: ${e.toString()}')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.transparent, // Hereda el color del layout
      body: Row(
        children: [
          // Panel izquierdo (30%) - Lista de ferias
          Container(
            width: MediaQuery.of(context).size.width * 0.3,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Padding(
                  padding: const EdgeInsets.all(16.0),
                  child: ElevatedButton(
                    onPressed: _mostrarFormularioCrear,
                    child: Text('Nueva feria'),
                  ),
                ),
                Expanded(
                  child: _isLoading
                      ? Center(child: CircularProgressIndicator())
                      : ListView.builder(
                          itemCount: _ferias.length,
                          itemBuilder: (context, index) {
                            final feria = _ferias[index];
                            return ListTile(
                              title: Text(feria['nombre'] ?? 'Sin nombre'),
                              subtitle: Text(feria['estado'] ?? ''),
                              // Texto atenuado si está archivada
                              titleTextStyle: TextStyle(
                                color: feria['estado'] == 'ARCHIVADA'
                                    ? Colors.grey
                                    : Colors.white,
                              ),
                              onTap: () {
                                // Al seleccionar, mostrar detalle en panel derecho
                              },
                            );
                          },
                        ),
                ),
              ],
            ),
          ),
          // Panel derecho (70%) - Detalle / formulario
          Container(
            width: MediaQuery.of(context).size.width * 0.7,
            child: Center(
              child: Text(
                'Seleccione una feria para ver su detalle',
                style: TextStyle(color: Colors.white54),
              ),
            ),
          ),
        ],
      ),
    );
  }

  // Abrir un diálogo para crear una nueva feria
  void _mostrarFormularioCrear() {
    showDialog(
      context: context,
      builder: (_) => Dialog(
        child: Container(
          padding: EdgeInsets.all(24),
          width: 500,
          child: _CrearFeriaForm(onFeriaCreada: _cargarFerias),
        ),
      ),
    );
  }
}

// Formulario de creación de feria (simplificado)
class _CrearFeriaForm extends StatefulWidget {
  final VoidCallback onFeriaCreada;
  _CrearFeriaForm({required this.onFeriaCreada});

  @override
  __CrearFeriaFormState createState() => __CrearFeriaFormState();
}

class __CrearFeriaFormState extends State<_CrearFeriaForm> {
  final _formKey = GlobalKey<FormState>();
  final _nombreController = TextEditingController();
  final _totalPuestosController = TextEditingController(text: '1');
  List<Map<String, dynamic>> _categorias = [];

  @override
  void initState() {
    super.initState();
    // Agregar categoría A por defecto (según manual)
    _categorias.add({
      'nombre': 'A',
      'puestos': TextEditingController(text: '1'),
      'precio': TextEditingController(),
    });
  }

  @override
  Widget build(BuildContext context) {
    return Form(
      key: _formKey,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('Crear nueva feria', style: TextStyle(fontSize: 20)),
          SizedBox(height: 16),
          // Nombre
          TextFormField(
            controller: _nombreController,
            decoration: InputDecoration(labelText: 'Nombre de la feria'),
            validator: (value) => value!.trim().isEmpty ? 'Campo obligatorio' : null,
          ),
          SizedBox(height: 12),
          // Días de funcionamiento (simplificado: checkbox)
          Text('Días de funcionamiento'),
          Wrap(
            children: [
              'LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO'
            ].map((dia) {
              return Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Checkbox(value: false, onChanged: (_) {}),
                  Text(dia),
                ],
              );
            }).toList(),
          ),
          SizedBox(height: 12),
          // Total de puestos
          TextFormField(
            controller: _totalPuestosController,
            decoration: InputDecoration(labelText: 'Total de puestos (1-50)'),
            keyboardType: TextInputType.number,
            validator: (value) {
              if (value!.isEmpty) return 'Obligatorio';
              int? p = int.tryParse(value);
              if (p == null) return 'Solo números';
              if (p < 1 || p > 50) return 'Debe estar entre 1 y 50';
              return null;
            },
          ),
          SizedBox(height: 12),
          // Categorías
          Text('Categorías'),
          ..._categorias.asMap().entries.map((entry) {
            int idx = entry.key;
            var cat = entry.value;
            return Row(
              children: [
                Expanded(
                  child: Text('Categoría ${cat['nombre']}'),
                ),
                Expanded(
                  child: TextFormField(
                    controller: cat['puestos'],
                    decoration: InputDecoration(labelText: 'Puestos'),
                    keyboardType: TextInputType.number,
                  ),
                ),
                Expanded(
                  child: TextFormField(
                    controller: cat['precio'],
                    decoration: InputDecoration(labelText: 'Precio'),
                    keyboardType: TextInputType.number,
                  ),
                ),
                IconButton(
                  icon: Icon(Icons.delete),
                  onPressed: idx == 0 ? null : () {
                    setState(() => _categorias.removeAt(idx));
                  },
                ),
              ],
            );
          }).toList(),
          if (_categorias.length < 10) // máximo de categorías razonable
            TextButton(
              onPressed: () {
                setState(() {
                  _categorias.add({
                    'nombre': String.fromCharCode(65 + _categorias.length), // B, C, D...
                    'puestos': TextEditingController(text: '1'),
                    'precio': TextEditingController(),
                  });
                });
              },
              child: Text('+ Agregar categoría'),
            ),
          SizedBox(height: 24),
          Row(
            mainAxisAlignment: MainAxisAlignment.end,
            children: [
              TextButton(
                onPressed: () => Navigator.pop(context),
                child: Text('Cancelar'),
              ),
              ElevatedButton(
                onPressed: _guardarFeria,
                child: Text('Guardar'),
              ),
            ],
          ),
        ],
      ),
    );
  }

  void _guardarFeria() async {
    if (!_formKey.currentState!.validate()) return;

    // Construir el payload
    final categoriasPayload = _categorias.map((cat) {
      return {
        'nombre': cat['nombre'],
        'puestos': int.tryParse(cat['puestos'].text) ?? 1,
        'precio': double.tryParse(cat['precio'].text) ?? 0.0,
      };
    }).toList();

    final body = {
      'nombre': _nombreController.text,
      'diasFuncionamiento': [], // Completar con los días seleccionados
      'totalPuestos': int.parse(_totalPuestosController.text),
      'categorias': categoriasPayload,
    };

    try {
      final response = await ApiClient.post('/ferias', body);
      if (response['success'] == true) {
        Navigator.pop(context);
        widget.onFeriaCreada();
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Feria creada exitosamente')),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error: ${e.toString()}')),
      );
    }
  }
}