package com.agendaferias.domain.entities;

import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "ferias")
public class Feria {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado de IDENTITY a AUTO
    private Long id;

    @Column(unique = true, nullable = false)
    private String nombre;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feria_dias", joinColumns = @JoinColumn(name = "feria_id"))
    @Column(name = "dia_semana")
    @Enumerated(EnumType.STRING)
    private Set<DiaSemana> diasFuncionamiento = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeriaEstado estado = FeriaEstado.ACTIVA;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    private LocalDate fechaArchivado;

    @OneToMany(mappedBy = "feria", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaInicioVigencia ASC")
    private List<FeriaConfiguracion> configuraciones = new ArrayList<>();

    public Feria() {}

    public Feria(String nombre, Set<DiaSemana> diasFuncionamiento) {
        this.nombre = nombre;
        this.diasFuncionamiento = diasFuncionamiento != null ? diasFuncionamiento : new HashSet<>();
        this.estado = FeriaEstado.ACTIVA;
        this.fechaCreacion = LocalDate.now();
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Set<DiaSemana> getDiasFuncionamiento() { return diasFuncionamiento; }
    public void setDiasFuncionamiento(Set<DiaSemana> diasFuncionamiento) { this.diasFuncionamiento = diasFuncionamiento; }

    public FeriaEstado getEstado() { return estado; }
    public void setEstado(FeriaEstado estado) { this.estado = estado; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaArchivado() { return fechaArchivado; }
    public void setFechaArchivado(LocalDate fechaArchivado) { this.fechaArchivado = fechaArchivado; }

    public List<FeriaConfiguracion> getConfiguraciones() { return configuraciones; }
    public void setConfiguraciones(List<FeriaConfiguracion> configuraciones) { this.configuraciones = configuraciones; }

    // Métodos de negocio
    public FeriaConfiguracion getConfiguracionVigente(LocalDate fecha) {
        return configuraciones.stream()
                .filter(c -> !c.getFechaInicioVigencia().isAfter(fecha) &&
                             (c.getFechaFinVigencia() == null || !c.getFechaFinVigencia().isBefore(fecha)))
                .findFirst()
                .orElse(null);
    }

    public FeriaConfiguracion getConfiguracionVigente() {
        return getConfiguracionVigente(LocalDate.now());
    }

    public void agregarConfiguracion(FeriaConfiguracion nuevaConfig) {
        configuraciones.stream()
                .filter(c -> c.getFechaFinVigencia() == null)
                .findFirst()
                .ifPresent(c -> c.setFechaFinVigencia(nuevaConfig.getFechaInicioVigencia().minusDays(1)));
        configuraciones.add(nuevaConfig);
        nuevaConfig.setFeria(this);
    }

    public void archivar() {
        this.estado = FeriaEstado.ARCHIVADA;
        this.fechaArchivado = LocalDate.now();
    }

    public static void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la feria no puede estar vacío.");
        }
    }
}