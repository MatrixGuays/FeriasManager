package com.agendaferias.api.controllers;

import com.agendaferias.api.dtos.DetalleDiaResponse;
import com.agendaferias.application.usecases.ObtenerDetalleDiaUseCase;
import com.agendaferias.application.usecases.ProyectarCalendarioUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/calendario")
public class CalendarioController {

    private final ProyectarCalendarioUseCase proyectarCalendarioUseCase;
    private final ObtenerDetalleDiaUseCase obtenerDetalleDiaUseCase;

    public CalendarioController(ProyectarCalendarioUseCase proyectarCalendarioUseCase,
                                ObtenerDetalleDiaUseCase obtenerDetalleDiaUseCase) {
        this.proyectarCalendarioUseCase = proyectarCalendarioUseCase;
        this.obtenerDetalleDiaUseCase = obtenerDetalleDiaUseCase;
    }

    @GetMapping
    public ResponseEntity<?> getCalendarioMensual(
            @RequestParam int anio,
            @RequestParam int mes) {
        try {
            Map<LocalDate, ProyectarCalendarioUseCase.EstadoDia> estadoDias =
                    proyectarCalendarioUseCase.ejecutar(anio, mes);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", estadoDias);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage()));
        }
    }

    @GetMapping("/dia")
    public ResponseEntity<?> getDetalleDia(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        try {
            DetalleDiaResponse detalle = obtenerDetalleDiaUseCase.ejecutar(fecha);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", detalle);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage()));
        }
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        Map<String, String> errorDetail = new HashMap<>();
        errorDetail.put("code", "ERROR");
        errorDetail.put("message", message);
        error.put("error", errorDetail);
        return error;
    }
}