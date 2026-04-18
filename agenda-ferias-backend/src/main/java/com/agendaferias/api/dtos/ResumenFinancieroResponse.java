package com.agendaferias.api.dtos;

import java.math.BigDecimal;

public class ResumenFinancieroResponse {
    private BigDecimal ingresosAutomaticos;
    private BigDecimal ingresosManuales;
    private BigDecimal gastos;
    private BigDecimal resultadoNeto;

    public ResumenFinancieroResponse(BigDecimal ingresosAutomaticos, BigDecimal ingresosManuales,
                                      BigDecimal gastos, BigDecimal resultadoNeto) {
        this.ingresosAutomaticos = ingresosAutomaticos;
        this.ingresosManuales = ingresosManuales;
        this.gastos = gastos;
        this.resultadoNeto = resultadoNeto;
    }

    // Getters y setters
    public BigDecimal getIngresosAutomaticos() { return ingresosAutomaticos; }
    public void setIngresosAutomaticos(BigDecimal ingresosAutomaticos) { this.ingresosAutomaticos = ingresosAutomaticos; }

    public BigDecimal getIngresosManuales() { return ingresosManuales; }
    public void setIngresosManuales(BigDecimal ingresosManuales) { this.ingresosManuales = ingresosManuales; }

    public BigDecimal getGastos() { return gastos; }
    public void setGastos(BigDecimal gastos) { this.gastos = gastos; }

    public BigDecimal getResultadoNeto() { return resultadoNeto; }
    public void setResultadoNeto(BigDecimal resultadoNeto) { this.resultadoNeto = resultadoNeto; }
}