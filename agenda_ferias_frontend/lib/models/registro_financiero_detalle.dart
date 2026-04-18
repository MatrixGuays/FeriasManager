// lib/models/registro_financiero_detalle.dart
class RegistroFinancieroDetalle {
  final int id;
  final int feriaId;
  final String feriaNombre;
  final String tipo; // 'INGRESO' o 'GASTO'
  final String concepto;
  final double monto;
  final String tipoPeriodo; // 'DIARIO', 'SEMANAL', 'MENSUAL'
  final String fechaInicio;
  final String? fechaFin;

  RegistroFinancieroDetalle({
    required this.id,
    required this.feriaId,
    required this.feriaNombre,
    required this.tipo,
    required this.concepto,
    required this.monto,
    required this.tipoPeriodo,
    required this.fechaInicio,
    this.fechaFin,
  });

  factory RegistroFinancieroDetalle.fromJson(Map<String, dynamic> json) {
    return RegistroFinancieroDetalle(
      id: json['id'],
      feriaId: json['feriaId'],
      feriaNombre: json['feriaNombre'],
      tipo: json['tipo'],
      concepto: json['concepto'],
      monto: (json['monto'] as num).toDouble(),
      tipoPeriodo: json['tipoPeriodo'],
      fechaInicio: json['fechaInicio'],
      fechaFin: json['fechaFin'],
    );
  }
}