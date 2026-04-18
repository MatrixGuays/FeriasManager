// lib/models/asignacion.dart
class Asignacion {
  final int id;
  final String feriaNombre;
  final String ferianteNombre;
  final String categoriaNombre;
  final int puestoNumero;
  final String tipo; // "REGULAR" u "OCASIONAL"
  final String fechaInicio;
  final String? fechaFin;
  final String estado; // "ACTIVA" o "CANCELADA"
  final List<String>? diasSemana; // para regulares
  final String? fechaTexto; // para ocasionales (formato "Viernes (06/03/2026)")

  Asignacion({
    required this.id,
    required this.feriaNombre,
    required this.ferianteNombre,
    required this.categoriaNombre,
    required this.puestoNumero,
    required this.tipo,
    required this.fechaInicio,
    this.fechaFin,
    required this.estado,
    this.diasSemana,
    this.fechaTexto,
  });

  factory Asignacion.fromJson(Map<String, dynamic> json) {
    return Asignacion(
      id: json['id'],
      feriaNombre: json['feriaNombre'],
      ferianteNombre: json['ferianteNombre'],
      categoriaNombre: json['categoriaNombre'],
      puestoNumero: json['puestoNumero'],
      tipo: json['tipo'],
      fechaInicio: json['fechaInicio'],
      fechaFin: json['fechaFin'],
      estado: json['estado'],
      diasSemana: json['diasSemana'] != null ? List<String>.from(json['diasSemana']) : null,
      fechaTexto: json['fechaTexto'],
    );
  }
}