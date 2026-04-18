package com.agendaferias;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AgendaFeriasBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgendaFeriasBackendApplication.class, args);
        System.out.println("✅ Backend de Agenda Ferias iniciado en http://localhost:8080");
    }
}