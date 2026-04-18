package com.agendaferias.api.dtos;

import com.agendaferias.domain.enums.DiaSemana;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class CrearFeriaRequest {
    public String nombre;
    public Set<DiaSemana> diasFuncionamiento;
    public Integer totalPuestos;
    public List<CategoriaDTO> categorias;

    public static class CategoriaDTO {
        public String nombre;
        public Integer puestos;
        public BigDecimal precio;
    }
}