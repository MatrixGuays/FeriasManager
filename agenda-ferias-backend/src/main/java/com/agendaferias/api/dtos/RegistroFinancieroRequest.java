package com.agendaferias.api.dtos;

import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RegistroFinancieroRequest {
    public Long feriaId;
    public TipoRegistroFinanciero tipo; // INGRESO o GASTO
    public String concepto;
    public BigDecimal monto;
    public TipoPeriodo tipoPeriodo; // DIARIO, SEMANAL, MENSUAL
    public LocalDate fechaInicio;
    public LocalDate fechaFin; // opcional, depende del período
}