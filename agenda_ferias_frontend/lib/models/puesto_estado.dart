// lib/models/puesto_estado.dart
// Representa un puesto con su número, categoría, estado y el nombre del feriante si está ocupado.
class PuestoEstado {
  final int numero;
  final String categoria;
  final bool ocupado;
  final int? asignacionId;        // null si está libre
  final String? ferianteNombre;   // nombre del feriante si ocupado, null si libre

  PuestoEstado({
    required this.numero,
    required this.categoria,
    required this.ocupado,
    this.asignacionId,
    this.ferianteNombre,
  });

  factory PuestoEstado.fromJson(Map<String, dynamic> json) {
    return PuestoEstado(
      numero: json['numero'],
      categoria: json['categoria'],
      ocupado: json['ocupado'],
      asignacionId: json['asignacionId'],
      ferianteNombre: json['ferianteNombre'],
    );
  }
}