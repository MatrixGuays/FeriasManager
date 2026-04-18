package com.agendaferias.api.dtos;

/**
 * Representa el estado de un puesto en una feria para un día específico.
 * Ahora incluye el nombre del feriante si está ocupado, para mostrarlo en la matriz.
 */
public class PuestoEstado {
    private int numero;               // Número de puesto (1..total)
    private String categoria;          // Categoría (A, B, etc.)
    private boolean ocupado;           // true si ocupado, false si libre
    private Long asignacionId;         // ID de la asignación (para cancelar)
    private String ferianteNombre;     // Nombre del feriante que ocupa el puesto (solo si ocupado)

    public PuestoEstado(int numero, String categoria, boolean ocupado, Long asignacionId, String ferianteNombre) {
        this.numero = numero;
        this.categoria = categoria;
        this.ocupado = ocupado;
        this.asignacionId = asignacionId;
        this.ferianteNombre = ferianteNombre;
    }

    // Getters y setters
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public boolean isOcupado() { return ocupado; }
    public void setOcupado(boolean ocupado) { this.ocupado = ocupado; }

    public Long getAsignacionId() { return asignacionId; }
    public void setAsignacionId(Long asignacionId) { this.asignacionId = asignacionId; }

    public String getFerianteNombre() { return ferianteNombre; }
    public void setFerianteNombre(String ferianteNombre) { this.ferianteNombre = ferianteNombre; }
}