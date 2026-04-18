// lib/models/resumen_financiero.dart
class ResumenFinanciero {
  final double ingresosAutomaticos;
  final double ingresosManuales;
  final double gastos;
  final double resultadoNeto;

  ResumenFinanciero({
    required this.ingresosAutomaticos,
    required this.ingresosManuales,
    required this.gastos,
    required this.resultadoNeto,
  });

  factory ResumenFinanciero.fromJson(Map<String, dynamic> json) {
    return ResumenFinanciero(
      ingresosAutomaticos: (json['ingresosAutomaticos'] as num).toDouble(),
      ingresosManuales: (json['ingresosManuales'] as num).toDouble(),
      gastos: (json['gastos'] as num).toDouble(),
      resultadoNeto: (json['resultadoNeto'] as num).toDouble(),
    );
  }
}