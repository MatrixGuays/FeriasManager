package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.CrearFerianteRequest;
import com.agendaferias.api.dtos.FerianteResponse;
import com.agendaferias.api.dtos.AsignacionResponse;
import com.agendaferias.application.usecases.ArchivarFerianteUseCase;
import com.agendaferias.application.usecases.CrearFerianteUseCase;
import com.agendaferias.application.usecases.EditarFerianteUseCase;
import com.agendaferias.domain.entities.Feriante;
import com.agendaferias.domain.enums.FerianteEstado;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.persistence.repositories.FerianteRepository;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/feriantes")
public class FerianteController {

    private static final Logger logger = LoggerFactory.getLogger(FerianteController.class);

    private final CrearFerianteUseCase crearFerianteUseCase;
    private final EditarFerianteUseCase editarFerianteUseCase;
    private final ArchivarFerianteUseCase archivarFerianteUseCase;
    private final FerianteRepository ferianteRepository;
    private final AsignacionRepository asignacionRepository;

    public FerianteController(CrearFerianteUseCase crearFerianteUseCase,
                              EditarFerianteUseCase editarFerianteUseCase,
                              ArchivarFerianteUseCase archivarFerianteUseCase,
                              FerianteRepository ferianteRepository,
                              AsignacionRepository asignacionRepository) {
        this.crearFerianteUseCase = crearFerianteUseCase;
        this.editarFerianteUseCase = editarFerianteUseCase;
        this.archivarFerianteUseCase = archivarFerianteUseCase;
        this.ferianteRepository = ferianteRepository;
        this.asignacionRepository = asignacionRepository;
    }

    // 1. Crear nuevo feriante
    @PostMapping
    public ResponseEntity<?> crearFeriante(@RequestBody CrearFerianteRequest request) {
        try {
            Feriante feriante = crearFerianteUseCase.ejecutar(
                    request.nombre,
                    request.apellido,
                    request.telefono,
                    request.rubro
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            Map<String, Long> data = new HashMap<>();
            data.put("id", feriante.getId());
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al crear feriante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al crear feriante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 2. Listar todos los feriantes
    @GetMapping
    public ResponseEntity<List<FerianteResponse>> listarFeriantes() {
        List<Feriante> feriantes = ferianteRepository.findAll();
        List<FerianteResponse> response = feriantes.stream()
                .map(FerianteResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // 3. Obtener detalle de un feriante por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerFeriante(@PathVariable Long id) {
        return ferianteRepository.findById(id)
                .<ResponseEntity<?>>map(feriante -> ResponseEntity.ok(FerianteResponse.fromEntity(feriante)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(errorResponse("Feriante no encontrado", "NOT_FOUND")));
    }

    // 4. Editar feriante
    @PutMapping("/{id}")
    public ResponseEntity<?> editarFeriante(@PathVariable Long id, @RequestBody CrearFerianteRequest request) {
        try {
            Feriante feriante = editarFerianteUseCase.ejecutar(
                    id,
                    request.nombre,
                    request.apellido,
                    request.telefono,
                    request.rubro
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feriante actualizado correctamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al editar feriante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al editar feriante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 5. Archivar feriante
    @PostMapping("/{id}/archivar")
    public ResponseEntity<?> archivarFeriante(@PathVariable Long id) {
        try {
            archivarFerianteUseCase.ejecutar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feriante archivado correctamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al archivar feriante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al archivar feriante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 6. Obtener asignaciones de un feriante
    @GetMapping("/{id}/asignaciones")
    public ResponseEntity<?> obtenerAsignacionesDeFeriante(@PathVariable Long id) {
        try {
            if (!ferianteRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(errorResponse("Feriante no encontrado", "NOT_FOUND"));
            }
            List<Asignacion> asignaciones = asignacionRepository.findByFerianteId(id);
            List<AsignacionResponse> response = asignaciones.stream()
                    .map(AsignacionResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error al obtener asignaciones del feriante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    // 7. Eliminar permanentemente un feriante (SOLO PARA ARCHIVO)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarFeriante(@PathVariable Long id) {
        try {
            // 1. Verificar que el feriante existe
            if (!ferianteRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(errorResponse("Feriante no encontrado", "NOT_FOUND"));
            }

            // 2. Validar que no tenga asignaciones
            if (asignacionRepository.existsByFerianteId(id)) {
                throw new IllegalStateException("No se puede eliminar, aun tiene asignaciones");
            }

            // 3. Si todo está bien, eliminar
            ferianteRepository.deleteById(id);
            logger.info("Feriante con ID {} eliminado permanentemente", id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feriante eliminado permanentemente");
            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            logger.error("Error al eliminar feriante: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorResponse(e.getMessage(), "HAS_DEPENDENCIES"));
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar feriante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }
// ... (imports y parte superior igual)

    // 8. Restaurar un feriante archivado (desde Archivo)
    @PostMapping("/{id}/restaurar")
    public ResponseEntity<?> restaurarFeriante(@PathVariable Long id) {
        try {
            Feriante feriante = ferianteRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Feriante no encontrado"));
            
            if (feriante.getEstado() != FerianteEstado.ARCHIVADO) {
                throw new IllegalStateException("El feriante no está archivado");
            }
            
            feriante.setEstado(FerianteEstado.ACTIVO);
            feriante.setFechaArchivado(null);
            ferianteRepository.save(feriante);
            
            logger.info("Feriante con ID {} restaurado", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Feriante restaurado correctamente");
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage(), "NOT_FOUND"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorResponse(e.getMessage(), "STATE_ERROR"));
        } catch (Exception e) {
            logger.error("Error al restaurar feriante", e);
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