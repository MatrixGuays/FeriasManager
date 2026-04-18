// lib/models/feria.dart
// Modelo de datos para una feria (resumen y detalle con configuraciones).
class Feria {
  final int id;
  final String nombre;
  final List<String> diasFuncionamiento; // ej: ["LUNES", "MIERCOLES"]
  final String estado; // "ACTIVA" o "ARCHIVADA"
  final String fechaCreacion;
  final String? fechaArchivado;

  Feria({
    required this.id,
    required this.nombre,
    required this.diasFuncionamiento,
    required this.estado,
    required this.fechaCreacion,
    this.fechaArchivado,
  });

  factory Feria.fromJson(Map<String, dynamic> json) {
    return Feria(
      id: json['id'],
      nombre: json['nombre'],
      diasFuncionamiento: List<String>.from(json['diasFuncionamiento']),
      estado: json['estado'],
      fechaCreacion: json['fechaCreacion'],
      fechaArchivado: json['fechaArchivado'],
    );
  }
}

// Versión detallada que incluye el historial de configuraciones
class FeriaDetalle extends Feria {
  final List<Configuracion> configuraciones;

  FeriaDetalle({
    required super.id,
    required super.nombre,
    required super.diasFuncionamiento,
    required super.estado,
    required super.fechaCreacion,
    super.fechaArchivado,
    required this.configuraciones,
  });

  factory FeriaDetalle.fromJson(Map<String, dynamic> json) {
    return FeriaDetalle(
      id: json['id'],
      nombre: json['nombre'],
      diasFuncionamiento: List<String>.from(json['diasFuncionamiento']),
      estado: json['estado'],
      fechaCreacion: json['fechaCreacion'],
      fechaArchivado: json['fechaArchivado'],
      configuraciones: (json['configuraciones'] as List)
          .map((c) => Configuracion.fromJson(c))
          .toList(),
    );
  }
}

class Configuracion {
  final int id;
  final String fechaInicioVigencia;
  final String? fechaFinVigencia;
  final int totalPuestos;
  final List<Categoria> categorias;

  Configuracion({
    required this.id,
    required this.fechaInicioVigencia,
    this.fechaFinVigencia,
    required this.totalPuestos,
    required this.categorias,
  });

  factory Configuracion.fromJson(Map<String, dynamic> json) {
    return Configuracion(
      id: json['id'],
      fechaInicioVigencia: json['fechaInicioVigencia'],
      fechaFinVigencia: json['fechaFinVigencia'],
      totalPuestos: json['totalPuestos'],
      categorias: (json['categorias'] as List)
          .map((c) => Categoria.fromJson(c))
          .toList(),
    );
  }
}

class Categoria {
  final int id;
  final String nombre;
  final int puestosAsignados;
  final double precio;

  Categoria({
    required this.id,
    required this.nombre,
    required this.puestosAsignados,
    required this.precio,
  });

  factory Categoria.fromJson(Map<String, dynamic> json) {
    return Categoria(
      id: json['id'],
      nombre: json['nombre'],
      puestosAsignados: json['puestosAsignados'],
      precio: json['precio'].toDouble(),
    );
  }
}