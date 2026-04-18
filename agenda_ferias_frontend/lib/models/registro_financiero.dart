// lib/models/registro_financiero.dart
class RegistroFinanciero {
  final int id;
  final String feriaNombre;
  final String tipo; // "INGRESO" o "GASTO"
  final String concepto;
  final double monto;
  final String tipoPeriodo; // "DIARIO", "SEMANAL", "MENSUAL"
  final String fechaInicio;
  final String? fechaFin;

  RegistroFinanciero({
    required this.id,
    required this.feriaNombre,
    required this.tipo,
    required this.concepto,
    required this.monto,
    required this.tipoPeriodo,
    required this.fechaInicio,
    this.fechaFin,
  });

  factory RegistroFinanciero.fromJson(Map<String, dynamic> json) {
    return RegistroFinanciero(
      id: json['id'],
      feriaNombre: json['feriaNombre'],
      tipo: json['tipo'],
      concepto: json['concepto'],
      monto: json['monto'].toDouble(),
      tipoPeriodo: json['tipoPeriodo'],
      fechaInicio: json['fechaInicio'],
      fechaFin: json['fechaFin'],
    );
  }
}