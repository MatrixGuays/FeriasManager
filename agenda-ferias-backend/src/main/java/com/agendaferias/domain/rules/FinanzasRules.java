package com.agendaferias.domain.rules;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.entities.Categoria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FinanzasRules {

    public static BigDecimal calcularTotal(List<Categoria> categorias, List<Asignacion> asignaciones, LocalDate fecha) {
        BigDecimal total = BigDecimal.ZERO;
        for (Asignacion a : asignaciones) {
            if (a.estaOcupadoEnFecha(fecha)) {
                Categoria cat = categorias.stream()
                        .filter(c -> c.getId().equals(a.getCategoria().getId()))
                        .findFirst()
                        .orElse(null);
                if (cat != null && cat.getPrecio() != null) {
                    total = total.add(cat.getPrecio());
                }
            }
        }
        return total;
    }
}