package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.FeriaConfiguracion;
import com.agendaferias.domain.enums.FeriaEstado;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ArchivoFeriaResponse {
    private Long id;
    private String nombre;
    private Set<String> diasFuncionamiento;
    private FeriaEstado estado;
    private LocalDate fechaCreacion;
    private LocalDate fechaArchivado;
    private List<ConfiguracionDTO> configuraciones;

    // Constructor vacío (necesario para Jackson)
    public ArchivoFeriaResponse() {}

    public ArchivoFeriaResponse(Feria feria) {
        this.id = feria.getId();
        this.nombre = feria.getNombre();
        this.diasFuncionamiento = feria.getDiasFuncionamiento().stream().map(Enum::name).collect(Collectors.toSet());
        this.estado = feria.getEstado();
        this.fechaCreacion = feria.getFechaCreacion();
        this.fechaArchivado = feria.getFechaArchivado();
        this.configuraciones = feria.getConfiguraciones().stream()
                .map(ConfiguracionDTO::new)
                .collect(Collectors.toList());
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Set<String> getDiasFuncionamiento() { return diasFuncionamiento; }
    public void setDiasFuncionamiento(Set<String> diasFuncionamiento) { this.diasFuncionamiento = diasFuncionamiento; }

    public FeriaEstado getEstado() { return estado; }
    public void setEstado(FeriaEstado estado) { this.estado = estado; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaArchivado() { return fechaArchivado; }
    public void setFechaArchivado(LocalDate fechaArchivado) { this.fechaArchivado = fechaArchivado; }

    public List<ConfiguracionDTO> getConfiguraciones() { return configuraciones; }
    public void setConfiguraciones(List<ConfiguracionDTO> configuraciones) { this.configuraciones = configuraciones; }

    // Clase interna ConfiguracionDTO
    public static class ConfiguracionDTO {
        private Long id;
        private LocalDate fechaInicioVigencia;
        private LocalDate fechaFinVigencia;
        private Integer totalPuestos;
        private List<CategoriaDTO> categorias;

        public ConfiguracionDTO() {}

        public ConfiguracionDTO(FeriaConfiguracion config) {
            this.id = config.getId();
            this.fechaInicioVigencia = config.getFechaInicioVigencia();
            this.fechaFinVigencia = config.getFechaFinVigencia();
            this.totalPuestos = config.getTotalPuestos();
            this.categorias = config.getCategorias().stream()
                    .map(c -> new CategoriaDTO(c.getId(), c.getNombre(), c.getPuestosAsignados(), c.getPrecio()))
                    .collect(Collectors.toList());
        }

        // Getters y setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public LocalDate getFechaInicioVigencia() { return fechaInicioVigencia; }
        public void setFechaInicioVigencia(LocalDate fechaInicioVigencia) { this.fechaInicioVigencia = fechaInicioVigencia; }

        public LocalDate getFechaFinVigencia() { return fechaFinVigencia; }
        public void setFechaFinVigencia(LocalDate fechaFinVigencia) { this.fechaFinVigencia = fechaFinVigencia; }

        public Integer getTotalPuestos() { return totalPuestos; }
        public void setTotalPuestos(Integer totalPuestos) { this.totalPuestos = totalPuestos; }

        public List<CategoriaDTO> getCategorias() { return categorias; }
        public void setCategorias(List<CategoriaDTO> categorias) { this.categorias = categorias; }
    }

    public static class CategoriaDTO {
        private Long id;
        private String nombre;
        private Integer puestosAsignados;
        private java.math.BigDecimal precio;

        public CategoriaDTO() {}

        public CategoriaDTO(Long id, String nombre, Integer puestosAsignados, java.math.BigDecimal precio) {
            this.id = id;
            this.nombre = nombre;
            this.puestosAsignados = puestosAsignados;
            this.precio = precio;
        }

        // Getters y setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public Integer getPuestosAsignados() { return puestosAsignados; }
        public void setPuestosAsignados(Integer puestosAsignados) { this.puestosAsignados = puestosAsignados; }

        public java.math.BigDecimal getPrecio() { return precio; }
        public void setPrecio(java.math.BigDecimal precio) { this.precio = precio; }
    }
}