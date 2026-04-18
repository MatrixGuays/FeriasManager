package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.RegistroFinancieroDetalleResponse;
import com.agendaferias.api.dtos.RegistroFinancieroRequest;
import com.agendaferias.api.dtos.ResumenFinancieroResponse;
import com.agendaferias.application.usecases.ObtenerResumenFinancieroUseCase;
import com.agendaferias.application.usecases.RegistrarIngresoManualUseCase;
import com.agendaferias.application.usecases.RegistrarGastoUseCase;
import com.agendaferias.domain.entities.RegistroFinanciero;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import com.agendaferias.persistence.repositories.RegistroFinancieroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/finanzas")
public class FinanzasController {

    private static final Logger logger = LoggerFactory.getLogger(FinanzasController.class);

    private final RegistrarIngresoManualUseCase registrarIngresoManualUseCase;
    private final RegistrarGastoUseCase registrarGastoUseCase;
    private final ObtenerResumenFinancieroUseCase obtenerResumenUseCase;
    private final RegistroFinancieroRepository registroRepository;

    public FinanzasController(RegistrarIngresoManualUseCase registrarIngresoManualUseCase,
                              RegistrarGastoUseCase registrarGastoUseCase,
                              ObtenerResumenFinancieroUseCase obtenerResumenUseCase,
                              RegistroFinancieroRepository registroRepository) {
        this.registrarIngresoManualUseCase = registrarIngresoManualUseCase;
        this.registrarGastoUseCase = registrarGastoUseCase;
        this.obtenerResumenUseCase = obtenerResumenUseCase;
        this.registroRepository = registroRepository;
    }

    @PostMapping("/ingresos")
    public ResponseEntity<?> registrarIngreso(@RequestBody RegistroFinancieroRequest request) {
        if (request.tipo != TipoRegistroFinanciero.INGRESO) {
            return ResponseEntity.badRequest().body(errorResponse("El tipo debe ser INGRESO", "VALIDATION_ERROR"));
        }
        try {
            RegistroFinanciero registro = registrarIngresoManualUseCase.ejecutar(
                    request.feriaId,
                    request.concepto,
                    request.monto,
                    request.tipoPeriodo,
                    request.fechaInicio,
                    request.fechaFin
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("id", registro.getId());
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al registrar ingreso: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al registrar ingreso", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @PostMapping("/gastos")
    public ResponseEntity<?> registrarGasto(@RequestBody RegistroFinancieroRequest request) {
        if (request.tipo != TipoRegistroFinanciero.GASTO) {
            return ResponseEntity.badRequest().body(errorResponse("El tipo debe ser GASTO", "VALIDATION_ERROR"));
        }
        try {
            RegistroFinanciero registro = registrarGastoUseCase.ejecutar(
                    request.feriaId,
                    request.concepto,
                    request.monto,
                    request.tipoPeriodo,
                    request.fechaInicio,
                    request.fechaFin
            );
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("id", registro.getId());
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al registrar gasto: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al registrar gasto", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @GetMapping("/resumen")
    public ResponseEntity<?> obtenerResumen(
            @RequestParam List<Long> ferias,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        try {
            ResumenFinancieroResponse resumen = obtenerResumenUseCase.ejecutar(ferias, desde, hasta);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", resumen);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al obtener resumen: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al obtener resumen", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @GetMapping("/detalle")
    public ResponseEntity<?> obtenerDetalleRegistros(
            @RequestParam List<Long> ferias,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        try {
            List<RegistroFinanciero> registros = registroRepository.findActivosEnRango(ferias, desde, hasta);
            List<RegistroFinancieroDetalleResponse> response = registros.stream()
                    .map(RegistroFinancieroDetalleResponse::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al obtener detalle: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al obtener detalle", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @PutMapping("/registros/{id}")
    public ResponseEntity<?> actualizarRegistro(@PathVariable Long id, @RequestBody RegistroFinancieroRequest request) {
        try {
            RegistroFinanciero original = registroRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Registro no encontrado"));

            original.setActivo(false);
            original.setFechaDesactivacion(LocalDate.now());

            RegistroFinanciero nuevo;
            if (original.getTipo() == TipoRegistroFinanciero.INGRESO) {
                nuevo = registrarIngresoManualUseCase.ejecutar(
                        original.getFeria().getId(),
                        request.concepto,
                        request.monto,
                        request.tipoPeriodo,
                        request.fechaInicio,
                        request.fechaFin
                );
            } else {
                nuevo = registrarGastoUseCase.ejecutar(
                        original.getFeria().getId(),
                        request.concepto,
                        request.monto,
                        request.tipoPeriodo,
                        request.fechaInicio,
                        request.fechaFin
                );
            }

            registroRepository.save(original);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Registro actualizado (nueva versión creada)");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al actualizar registro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar registro", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error interno del servidor", "INTERNAL_ERROR"));
        }
    }

    @DeleteMapping("/registros/{id}")
    public ResponseEntity<?> eliminarRegistro(@PathVariable Long id) {
        try {
            RegistroFinanciero registro = registroRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Registro no encontrado"));
            registro.setActivo(false);
            registro.setFechaDesactivacion(LocalDate.now());
            registroRepository.save(registro);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", "Registro eliminado");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Error al eliminar registro: {}", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar registro", e);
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