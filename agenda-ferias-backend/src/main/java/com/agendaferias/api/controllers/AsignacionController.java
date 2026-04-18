package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.AsignacionResponse;
import com.agendaferias.api.dtos.AusenciaRequest;
import com.agendaferias.api.dtos.CrearAsignacionRequest;
import com.agendaferias.application.usecases.CancelarAsignacionUseCase;
import com.agendaferias.application.usecases.CrearAsignacionUseCase;
import com.agendaferias.application.usecases.RegistrarAusenciaUseCase;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/asignaciones")
public class AsignacionController {

    private static final Logger logger = LoggerFactory.getLogger(AsignacionController.class);

    private final CrearAsignacionUseCase crearAsignacionUseCase;
    private final CancelarAsignacionUseCase cancelarAsignacionUseCase;
    private final RegistrarAusenciaUseCase registrarAusenciaUseCase;
    private final AsignacionRepository asignacionRepository;

    public AsignacionController(CrearAsignacionUseCase crearAsignacionUseCase,
                                CancelarAsignacionUseCase cancelarAsignacionUseCase,
                                RegistrarAusenciaUseCase registrarAusenciaUseCase,
                                AsignacionRepository asignacionRepository) {
        this.crearAsignacionUseCase = crearAsignacionUseCase;
        this.cancelarAsignacionUseCase = cancelarAsignacionUseCase;
        this.registrarAusenciaUseCase = registrarAusenciaUseCase;
        this.asignacionRepository = asignacionRepository;
    }

    @PostMapping
    public ResponseEntity<?> crearAsignacion(@RequestBody CrearAsignacionRequest request) {
        logger.info("Recibida petición para crear asignación: {}", request);
        try {
            Asignacion asignacion = crearAsignacionUseCase.ejecutar(
                    request.feriaId,
                    request.ferianteId,
                    request.categoriaId,
                    request.puestoNumero,
                    request.tipo,
                    request.diasSemana,
                    request.fechaInicio
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            Map<String, Long> data = new HashMap<>();
            data.put("id", asignacion.getId());
            response.put("data", data);
            logger.info("Asignación creada con ID: {}", asignacion.getId());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al crear asignación: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al crear asignación", e);
            return ResponseEntity.badRequest().body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarAsignacion(@PathVariable Long id) {
        try {
            cancelarAsignacionUseCase.ejecutar(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Asignación cancelada correctamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        }
    }

    @PostMapping("/{id}/ausencias")
    public ResponseEntity<?> registrarAusencia(@PathVariable Long id, @RequestBody AusenciaRequest request) {
        try {
            registrarAusenciaUseCase.ejecutar(id, request.fecha);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Ausencia registrada");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        }
    }

    @GetMapping
    public ResponseEntity<?> consultarAsignaciones(
            @RequestParam Long feriaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        try {
            List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feriaId, fecha);
            List<AsignacionResponse> response = asignaciones.stream()
                    .map(AsignacionResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "ERROR"));
        }
    }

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