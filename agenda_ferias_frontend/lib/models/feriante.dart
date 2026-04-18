// lib/models/feriante.dart
// Modelo de datos para un feriante (incluye rubro).
class Feriante {
  final int id;
  final String nombre;
  final String apellido;
  final String telefono;
  final String rubro;
  final String estado;
  final String fechaCreacion;
  final String? fechaArchivado;

  Feriante({
    required this.id,
    required this.nombre,
    required this.apellido,
    required this.telefono,
    required this.rubro,
    required this.estado,
    required this.fechaCreacion,
    this.fechaArchivado,
  });

  factory Feriante.fromJson(Map<String, dynamic> json) {
    return Feriante(
      id: json['id'],
      nombre: json['nombre'] ?? '',
      apellido: json['apellido'] ?? '',
      telefono: json['telefono'] ?? '',
      rubro: json['rubro'] ?? '',
      estado: json['estado'] ?? '',
      fechaCreacion: json['fechaCreacion'] ?? '',
      fechaArchivado: json['fechaArchivado'],
    );
  }
}

class FerianteDetalle extends Feriante {
  FerianteDetalle({
    required super.id,
    required super.nombre,
    required super.apellido,
    required super.telefono,
    required super.rubro,
    required super.estado,
    required super.fechaCreacion,
    super.fechaArchivado,
  });

  factory FerianteDetalle.fromJson(Map<String, dynamic> json) {
    return FerianteDetalle(
      id: json['id'],
      nombre: json['nombre'] ?? '',
      apellido: json['apellido'] ?? '',
      telefono: json['telefono'] ?? '',
      rubro: json['rubro'] ?? '',
      estado: json['estado'] ?? '',
      fechaCreacion: json['fechaCreacion'] ?? '',
      fechaArchivado: json['fechaArchivado'],
    );
  }
}