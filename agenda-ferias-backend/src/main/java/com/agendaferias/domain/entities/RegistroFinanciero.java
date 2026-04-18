package com.agendaferias.domain.entities;

import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "registros_financieros")
public class RegistroFinanciero {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @ManyToOne
    @JoinColumn(name = "feria_id", nullable = false)
    private Feria feria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoRegistroFinanciero tipo;

    @Column(nullable = false)
    private String concepto;

    @Column(nullable = false)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPeriodo tipoPeriodo;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activo = true;

    private LocalDate fechaDesactivacion;

    public RegistroFinanciero() {}

    public RegistroFinanciero(Feria feria, TipoRegistroFinanciero tipo, String concepto,
                              BigDecimal monto, TipoPeriodo tipoPeriodo, LocalDate fechaInicio, LocalDate fechaFin) {
        this.feria = feria;
        this.tipo = tipo;
        this.concepto = concepto;
        this.monto = monto;
        this.tipoPeriodo = tipoPeriodo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.activo = true;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Feria getFeria() { return feria; }
    public void setFeria(Feria feria) { this.feria = feria; }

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

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDate getFechaDesactivacion() { return fechaDesactivacion; }
    public void setFechaDesactivacion(LocalDate fechaDesactivacion) { this.fechaDesactivacion = fechaDesactivacion; }
}