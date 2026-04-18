package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.FeriaConfiguracion;
import com.agendaferias.domain.entities.Categoria;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Esta clase define cómo se envía la información detallada de una feria al frontend.
 * Incluye los datos básicos y todas sus configuraciones históricas.
 */
public class FeriaDetalleResponse {
    public Long id;
    public String nombre;
    public Set<String> diasFuncionamiento;  // Días como texto, ej: "LUNES"
    public FeriaEstado estado;
    public LocalDate fechaCreacion;
    public LocalDate fechaArchivado;
    public List<ConfiguracionDTO> configuraciones;  // Historial de configuraciones

    // Constructor que llena los datos desde la entidad Feria
    public FeriaDetalleResponse(Feria feria) {
        this.id = feria.getId();
        this.nombre = feria.getNombre();
        this.diasFuncionamiento = feria.getDiasFuncionamiento()
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        this.estado = feria.getEstado();
        this.fechaCreacion = feria.getFechaCreacion();
        this.fechaArchivado = feria.getFechaArchivado();
        this.configuraciones = feria.getConfiguraciones()
                .stream()
                .map(ConfiguracionDTO::new)
                .collect(Collectors.toList());
    }

    // DTO interno para una configuración (versión de la feria)
    public static class ConfiguracionDTO {
        public Long id;
        public LocalDate fechaInicioVigencia;
        public LocalDate fechaFinVigencia;
        public Integer totalPuestos;
        public List<CategoriaDTO> categorias;

        public ConfiguracionDTO(FeriaConfiguracion config) {
            this.id = config.getId();
            this.fechaInicioVigencia = config.getFechaInicioVigencia();
            this.fechaFinVigencia = config.getFechaFinVigencia();
            this.totalPuestos = config.getTotalPuestos();
            this.categorias = config.getCategorias()
                    .stream()
                    .map(CategoriaDTO::new)
                    .collect(Collectors.toList());
        }
    }

    // DTO interno para una categoría
    public static class CategoriaDTO {
        public Long id;
        public String nombre;
        public Integer puestosAsignados;
        public BigDecimal precio;

        public CategoriaDTO(Categoria categoria) {
            this.id = categoria.getId();
            this.nombre = categoria.getNombre();
            this.puestosAsignados = categoria.getPuestosAsignados();
            this.precio = categoria.getPrecio();
        }
    }
}