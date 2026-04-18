package com.agendaferias.api.dtos;

import com.agendaferias.domain.enums.FeriaEstado;
import java.time.LocalDate;
import java.util.List;

public class DetalleDiaResponse {
    private LocalDate fecha;
    private List<InfoFeria> ferias;

    public DetalleDiaResponse(LocalDate fecha, List<InfoFeria> ferias) {
        this.fecha = fecha;
        this.ferias = ferias;
    }

    // Getters y setters
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public List<InfoFeria> getFerias() { return ferias; }
    public void setFerias(List<InfoFeria> ferias) { this.ferias = ferias; }

    public static class InfoFeria {
        private Long id;
        private String nombre;
        private FeriaEstado estado;
        private int puestosTotales;
        private int puestosOcupados;
        private int puestosLibres;
        private List<AsignacionResponse> asignaciones;
        private List<AdvertenciaRubro> advertenciasRubro;

        // Constructor actualizado con el nuevo parámetro 'estado'
        public InfoFeria(Long id, String nombre, FeriaEstado estado, int puestosTotales, int puestosOcupados,
                         List<AsignacionResponse> asignaciones, List<AdvertenciaRubro> advertenciasRubro) {
            this.id = id;
            this.nombre = nombre;
            this.estado = estado;
            this.puestosTotales = puestosTotales;
            this.puestosOcupados = puestosOcupados;
            this.puestosLibres = puestosTotales - puestosOcupados;
            this.asignaciones = asignaciones;
            this.advertenciasRubro = advertenciasRubro;
        }

        // Getters y setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public FeriaEstado getEstado() { return estado; }
        public void setEstado(FeriaEstado estado) { this.estado = estado; }

        public int getPuestosTotales() { return puestosTotales; }
        public void setPuestosTotales(int puestosTotales) { this.puestosTotales = puestosTotales; }

        public int getPuestosOcupados() { return puestosOcupados; }
        public void setPuestosOcupados(int puestosOcupados) { this.puestosOcupados = puestosOcupados; }

        public int getPuestosLibres() { return puestosLibres; }
        public void setPuestosLibres(int puestosLibres) { this.puestosLibres = puestosLibres; }

        public List<AsignacionResponse> getAsignaciones() { return asignaciones; }
        public void setAsignaciones(List<AsignacionResponse> asignaciones) { this.asignaciones = asignaciones; }

        public List<AdvertenciaRubro> getAdvertenciasRubro() { return advertenciasRubro; }
        public void setAdvertenciasRubro(List<AdvertenciaRubro> advertenciasRubro) { this.advertenciasRubro = advertenciasRubro; }
    }

    public static class AdvertenciaRubro {
        private String rubro;
        private List<String> feriantes;

        public AdvertenciaRubro(String rubro, List<String> feriantes) {
            this.rubro = rubro;
            this.feriantes = feriantes;
        }

        public String getRubro() { return rubro; }
        public void setRubro(String rubro) { this.rubro = rubro; }

        public List<String> getFeriantes() { return feriantes; }
        public void setFeriantes(List<String> feriantes) { this.feriantes = feriantes; }
    }
}