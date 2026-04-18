package com.agendaferias.shared.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException e) {
        logger.error("Error de validación: {}", e.getMessage());
        return ResponseEntity.badRequest().body(errorResponse(e.getMessage(), "VALIDATION_ERROR"));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleIllegalState(IllegalStateException e) {
        logger.error("Error de estado: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(errorResponse(e.getMessage(), "STATE_ERROR"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception e) {
        logger.error("Error inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse("Ocurrió un error inesperado. Intente nuevamente.", "INTERNAL_ERROR"));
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