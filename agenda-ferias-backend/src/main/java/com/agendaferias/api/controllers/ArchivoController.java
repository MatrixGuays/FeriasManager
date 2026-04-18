package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.ArchivoFeriaResponse;
import com.agendaferias.api.dtos.ArchivoFerianteResponse;
import com.agendaferias.application.usecases.archivo.ObtenerHistorialFeriaUseCase;
import com.agendaferias.application.usecases.archivo.ObtenerHistorialFerianteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/archivo")
public class ArchivoController {

    private static final Logger logger = LoggerFactory.getLogger(ArchivoController.class);

    private final ObtenerHistorialFeriaUseCase obtenerHistorialFeriaUseCase;
    private final ObtenerHistorialFerianteUseCase obtenerHistorialFerianteUseCase;

    public ArchivoController(ObtenerHistorialFeriaUseCase obtenerHistorialFeriaUseCase,
                             ObtenerHistorialFerianteUseCase obtenerHistorialFerianteUseCase) {
        this.obtenerHistorialFeriaUseCase = obtenerHistorialFeriaUseCase;
        this.obtenerHistorialFerianteUseCase = obtenerHistorialFerianteUseCase;
    }

    @GetMapping("/ferias/{id}")
    public ResponseEntity<?> obtenerHistorialFeria(@PathVariable Long id) {
        try {
            ArchivoFeriaResponse response = obtenerHistorialFeriaUseCase.ejecutar(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al obtener historial de feria {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage(), "NOT_FOUND"));
        } catch (Exception e) {
            logger.error("Error inesperado al obtener historial de feria " + id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @GetMapping("/feriantes/{id}")
    public ResponseEntity<?> obtenerHistorialFeriante(@PathVariable Long id) {
        try {
            ArchivoFerianteResponse response = obtenerHistorialFerianteUseCase.ejecutar(id);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al obtener historial de feriante {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage(), "NOT_FOUND"));
        } catch (Exception e) {
            logger.error("Error inesperado al obtener historial de feriante " + id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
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