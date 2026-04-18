package com.agendaferias.domain.entities;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "feria_configuraciones")
public class FeriaConfiguracion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @ManyToOne
    @JoinColumn(name = "feria_id", nullable = false)
    private Feria feria;

    @Column(nullable = false)
    private LocalDate fechaInicioVigencia;

    private LocalDate fechaFinVigencia;

    @Column(nullable = false)
    private Integer totalPuestos;

    @OneToMany(mappedBy = "configuracion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Categoria> categorias = new ArrayList<>();

    public FeriaConfiguracion() {}

    public FeriaConfiguracion(Feria feria, LocalDate fechaInicioVigencia, Integer totalPuestos) {
        this.feria = feria;
        this.fechaInicioVigencia = fechaInicioVigencia;
        this.totalPuestos = totalPuestos;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Feria getFeria() { return feria; }
    public void setFeria(Feria feria) { this.feria = feria; }

    public LocalDate getFechaInicioVigencia() { return fechaInicioVigencia; }
    public void setFechaInicioVigencia(LocalDate fechaInicioVigencia) { this.fechaInicioVigencia = fechaInicioVigencia; }

    public LocalDate getFechaFinVigencia() { return fechaFinVigencia; }
    public void setFechaFinVigencia(LocalDate fechaFinVigencia) { this.fechaFinVigencia = fechaFinVigencia; }

    public Integer getTotalPuestos() { return totalPuestos; }
    public void setTotalPuestos(Integer totalPuestos) { this.totalPuestos = totalPuestos; }

    public List<Categoria> getCategorias() { return categorias; }
    public void setCategorias(List<Categoria> categorias) { this.categorias = categorias; }

    // Métodos de negocio
    public static Integer normalizarTotalPuestos(Integer puestos) {
        if (puestos == null) return 1;
        if (puestos < 1) return 1;
        if (puestos > 50) return 50;
        return puestos;
    }

    public int sumaPuestosCategorias() {
        return categorias.stream().mapToInt(Categoria::getPuestosAsignados).sum();
    }

    public boolean validarCoherenciaPuestos() {
        return sumaPuestosCategorias() == totalPuestos;
    }
}