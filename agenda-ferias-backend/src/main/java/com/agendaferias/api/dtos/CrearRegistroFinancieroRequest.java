package com.agendaferias.api.dtos;

import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import java.time.LocalDate;

public class CrearRegistroFinancieroRequest {
    public Long feriaId;
    public TipoRegistroFinanciero tipo; // INGRESO o GASTO
    public String concepto;
    public Double monto;
    public TipoPeriodo tipoPeriodo; // DIARIO, SEMANAL, MENSUAL
    public LocalDate fechaInicio;
    public LocalDate fechaFin; // null para DIARIO o MENSUAL
}