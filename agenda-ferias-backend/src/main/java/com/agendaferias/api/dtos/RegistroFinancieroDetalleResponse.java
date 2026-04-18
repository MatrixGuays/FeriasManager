package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.RegistroFinanciero;
import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RegistroFinancieroDetalleResponse {
    private Long id;
    private Long feriaId;
    private String feriaNombre;
    private TipoRegistroFinanciero tipo;
    private String concepto;
    private BigDecimal monto;
    private TipoPeriodo tipoPeriodo;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public RegistroFinancieroDetalleResponse(RegistroFinanciero registro) {
        this.id = registro.getId();
        this.feriaId = registro.getFeria().getId();
        this.feriaNombre = registro.getFeria().getNombre();
        this.tipo = registro.getTipo();
        this.concepto = registro.getConcepto();
        this.monto = registro.getMonto();
        this.tipoPeriodo = registro.getTipoPeriodo();
        this.fechaInicio = registro.getFechaInicio();
        this.fechaFin = registro.getFechaFin();
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFeriaId() { return feriaId; }
    public void setFeriaId(Long feriaId) { this.feriaId = feriaId; }

    public String getFeriaNombre() { return feriaNombre; }
    public void setFeriaNombre(String feriaNombre) { this.feriaNombre = feriaNombre; }

    public TipoRegistroFinanciero getTipo() { return tipo; }
    public void setTipo(TipoRegistroFinanciero tipo) { this.tipo = tipo; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public TipoPeriodo getTipoPeriodo() { return tipoPeriodo; }
    public void setTipoPeriodo(TipoPeriodo tipoPeriodo) { this.tipoPeriodo = tipoPeriodo; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
}