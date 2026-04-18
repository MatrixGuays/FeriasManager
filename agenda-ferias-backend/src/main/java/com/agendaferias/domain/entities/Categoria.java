package com.agendaferias.domain.entities;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @ManyToOne
    @JoinColumn(name = "configuracion_id", nullable = false)
    private FeriaConfiguracion configuracion;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private Integer puestosAsignados;

    @Column(nullable = false)
    private BigDecimal precio;

    public Categoria() {}

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public FeriaConfiguracion getConfiguracion() { return configuracion; }
    public void setConfiguracion(FeriaConfiguracion configuracion) { this.configuracion = configuracion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getPuestosAsignados() { return puestosAsignados; }
    public void setPuestosAsignados(Integer puestos) {
        if (puestos == null || puestos < 1) {
            this.puestosAsignados = 1;
        } else {
            this.puestosAsignados = puestos;
        }
    }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
}