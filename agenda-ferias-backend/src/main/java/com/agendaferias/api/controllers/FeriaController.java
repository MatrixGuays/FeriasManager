package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.CrearFeriaRequest;
import com.agendaferias.api.dtos.FeriaDetalleResponse;
import com.agendaferias.api.dtos.FeriaResponse;
import com.agendaferias.api.dtos.PuestoEstado;
import com.agendaferias.application.usecases.CambiarConfiguracionFeriaUseCase;
import com.agendaferias.application.usecases.CrearFeriaUseCase;
import com.agendaferias.application.usecases.ObtenerPuestosFeriaUseCase;
import com.agendaferias.domain.entities.Categoria;
import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.FeriaConfiguracion;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado; // 👈 IMPORTACIÓN NECESARIA
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaConfiguracionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ferias")
public class FeriaController {

    private static final Logger logger = LoggerFactory.getLogger(FeriaController.class);

    private final CrearFeriaUseCase crearFeriaUseCase;
    private final CambiarConfiguracionFeriaUseCase cambiarConfiguracionUseCase;
    private final FeriaRepository feriaRepository;
    private final ObtenerPuestosFeriaUseCase obtenerPuestosUseCase;
    private final AsignacionRepository asignacionRepository;
    private final FeriaConfiguracionRepository feriaConfiguracionRepository;

    public FeriaController(CrearFeriaUseCase crearFeriaUseCase,
                           CambiarConfiguracionFeriaUseCase cambiarConfiguracionUseCase,
                           FeriaRepository feriaRepository,
                           ObtenerPuestosFeriaUseCase obtenerPuestosUseCase,
                           AsignacionRepository asignacionRepository,
                           FeriaConfiguracionRepository feriaConfiguracionRepository) {
        this.crearFeriaUseCase = crearFeriaUseCase;
        this.cambiarConfiguracionUseCase = cambiarConfiguracionUseCase;
        this.feriaRepository = feriaRepository;
        this.obtenerPuestosUseCase = obtenerPuestosUseCase;
        this.asignacionRepository = asignacionRepository;
        this.feriaConfiguracionRepository = feriaConfiguracionRepository;
    }

    // 1. Crear una nueva feria
    @PostMapping
    public ResponseEntity<?> crearFeria(@RequestBody CrearFeriaRequest request) {
        try {
            List<CrearFeriaUseCase.CategoriaDTO> categorias = request.categorias.stream()
                    .map(dto -> new CrearFeriaUseCase.CategoriaDTO(
                            dto.nombre,
                            dto.puestos,
                            dto.precio))
                    .collect(Collectors.toList());

            Feria feria = crearFeriaUseCase.ejecutar(
                    request.nombre,
                    request.diasFuncionamiento,
                    request.totalPuestos,
                    categorias
            );

            Map<String, Object> data = new HashMap<>();
            Map<String, Long> feriaId = new HashMap<>();
            feriaId.put("feriaId", feria.getId());
            data.put("success", true);
            data.put("data", feriaId);

            return ResponseEntity.ok(data);

        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al crear feria: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al crear feria", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 2. Listar todas las ferias (resumen)
    @GetMapping
    public ResponseEntity<List<FeriaResponse>> listarFerias() {
        List<Feria> ferias = feriaRepository.findAll(); // Devuelve todas, activas y archivadas
        List<FeriaResponse> response = ferias.stream()
                .map(FeriaResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // 3. Obtener estado de los puestos para un día de la semana
    @GetMapping("/{id}/puestos")
    public ResponseEntity<?> obtenerPuestos(@PathVariable Long id,
                                            @RequestParam(required = false) String dia) {
        try {
            DiaSemana diaSemana = null;
            if (dia != null) {
                diaSemana = DiaSemana.valueOf(dia.toUpperCase());
            }
            List<PuestoEstado> puestos = obtenerPuestosUseCase.ejecutar(id, diaSemana);
            return ResponseEntity.ok(puestos);
        } catch (IllegalArgumentException e) {
            logger.error("Error al obtener puestos: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al obtener puestos", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 4. Obtener detalle completo de una feria (con historial)
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerFeria(@PathVariable Long id) {
        return feriaRepository.findById(id)
                .<ResponseEntity<?>>map(feria -> ResponseEntity.ok(new FeriaDetalleResponse(feria)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(errorResponse("Feria no encontrada", "NOT_FOUND")));
    }

    // 5. Editar una feria
    @PutMapping("/{id}")
    public ResponseEntity<?> editarFeria(@PathVariable Long id, @RequestBody CrearFeriaRequest request) {
        try {
            Feria feria = feriaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));

            boolean requiereNuevaConfig = false;

            // Cambios en nombre y días (no crean historial)
            if (request.nombre != null && !request.nombre.trim().isEmpty()
                    && !request.nombre.equals(feria.getNombre())) {
                if (feriaRepository.existsByNombreIgnoreCase(request.nombre)) {
                    throw new IllegalArgumentException("Ya existe una feria con ese nombre.");
                }
                feria.setNombre(request.nombre);
            }

            if (request.diasFuncionamiento != null && !request.diasFuncionamiento.isEmpty()) {
                feria.setDiasFuncionamiento(request.diasFuncionamiento);
            }

            // Verificar cambios en configuración
            if (request.totalPuestos != null || request.categorias != null) {
                FeriaConfiguracion configActual = feria.getConfiguracionVigente();

                if (configActual == null) {
                    requiereNuevaConfig = true;
                } else {
                    if (request.totalPuestos != null
                            && !request.totalPuestos.equals(configActual.getTotalPuestos())) {
                        requiereNuevaConfig = true;
                    }
                    if (request.categorias != null) {
                        if (request.categorias.size() != configActual.getCategorias().size()) {
                            requiereNuevaConfig = true;
                        } else {
                            for (int i = 0; i < request.categorias.size(); i++) {
                                CrearFeriaRequest.CategoriaDTO dto = request.categorias.get(i);
                                Categoria cat = configActual.getCategorias().get(i);
                                if (!dto.nombre.equals(cat.getNombre())
                                        || !dto.puestos.equals(cat.getPuestosAsignados())
                                        || dto.precio.compareTo(cat.getPrecio()) != 0) {
                                    requiereNuevaConfig = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            if (requiereNuevaConfig) {
                Integer nuevoTotal = request.totalPuestos != null
                        ? FeriaConfiguracion.normalizarTotalPuestos(request.totalPuestos)
                        : feria.getConfiguracionVigente().getTotalPuestos();

                List<CrearFeriaUseCase.CategoriaDTO> categorias = request.categorias != null
                        ? request.categorias.stream()
                            .map(dto -> new CrearFeriaUseCase.CategoriaDTO(dto.nombre, dto.puestos, dto.precio))
                            .collect(Collectors.toList())
                        : null;

                feria = cambiarConfiguracionUseCase.ejecutar(id, nuevoTotal, categorias);
            } else {
                feriaRepository.save(feria);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feria actualizada correctamente");
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.error("Error al editar feria: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al editar feria", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 6. Archivar una feria
    @PostMapping("/{id}/archivar")
    public ResponseEntity<?> archivarFeria(@PathVariable Long id) {
        try {
            Feria feria = feriaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));
            feria.archivar();
            feriaRepository.save(feria);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feria archivada correctamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al archivar feria: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al archivar feria", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 7. Eliminar permanentemente una feria (SOLO PARA ARCHIVO)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarFeria(@PathVariable Long id) {
        try {
            if (!feriaRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(errorResponse("Feria no encontrada", "NOT_FOUND"));
            }
            if (asignacionRepository.existsByFeriaId(id)) {
                throw new IllegalStateException("No se puede eliminar, aun tiene asignaciones");
            }
            if (feriaConfiguracionRepository.existsByFeriaId(id)) {
                throw new IllegalStateException("No se puede eliminar, aun tiene configuraciones históricas");
            }
            feriaRepository.deleteById(id);
            logger.info("Feria con ID {} eliminada permanentemente", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feria eliminada permanentemente");
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            logger.error("Error al eliminar feria: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorResponse(e.getMessage(), "HAS_DEPENDENCIES"));
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar feria", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 8. Restaurar una feria archivada (desde Archivo)
    @PostMapping("/{id}/restaurar")
    public ResponseEntity<?> restaurarFeria(@PathVariable Long id) {
        try {
            Feria feria = feriaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));
            if (feria.getEstado() != FeriaEstado.ARCHIVADA) {
                throw new IllegalStateException("La feria no está archivada");
            }
            feria.setEstado(FeriaEstado.ACTIVA);
            feria.setFechaArchivado(null);
            feriaRepository.save(feria);
            logger.info("Feria con ID {} restaurada", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feria restaurada correctamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage(), "NOT_FOUND"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorResponse(e.getMessage(), "STATE_ERROR"));
        } catch (Exception e) {
            logger.error("Error al restaurar feria", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // Método auxiliar para respuestas de error
    private Map<String, Object> errorResponse(String message, String code) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        Map<String, String> errorDetail = new HashMap<>();
        errorDetail.put("code", code);
        errorDetail.put("message", message);
        error.put("error", errorDetail);
        return error;
    }
}