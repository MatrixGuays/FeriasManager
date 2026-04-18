package com.agendaferias.domain.entities;

import com.agendaferias.domain.enums.FerianteEstado;
import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "feriantes")
public class Feriante {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // Cambiado
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    private String telefono;

    @Column(nullable = false)
    private String rubro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FerianteEstado estado = FerianteEstado.ACTIVO;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    private LocalDate fechaArchivado;

    public Feriante() {}

    public Feriante(String nombre, String apellido, String telefono, String rubro) {
        validarNombreApellido(nombre, "nombre");
        validarNombreApellido(apellido, "apellido");
        validarTelefono(telefono);
        validarRubro(rubro);
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.telefono = telefono.trim();
        this.rubro = rubro.trim();
        this.estado = FerianteEstado.ACTIVO;
        this.fechaCreacion = LocalDate.now();
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { 
        validarNombreApellido(nombre, "nombre");
        this.nombre = nombre.trim(); 
    }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { 
        validarNombreApellido(apellido, "apellido");
        this.apellido = apellido.trim(); 
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { 
        validarTelefono(telefono);
        this.telefono = telefono.trim(); 
    }

    public String getRubro() { return rubro; }
    public void setRubro(String rubro) { 
        validarRubro(rubro);
        this.rubro = rubro.trim(); 
    }

    public FerianteEstado getEstado() { return estado; }
    public void setEstado(FerianteEstado estado) { this.estado = estado; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaArchivado() { return fechaArchivado; }
    public void setFechaArchivado(LocalDate fechaArchivado) { this.fechaArchivado = fechaArchivado; }

    // Validaciones
    private void validarNombreApellido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El " + campo + " no puede estar vacío.");
        }
        if (!valor.matches("^[a-zA-ZáéíóúñÑ\\s]+$")) {
            throw new IllegalArgumentException("El " + campo + " solo puede contener letras.");
        }
    }

    private void validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        if (!telefono.matches("^[0-9]+$")) {
            throw new IllegalArgumentException("El teléfono solo puede contener números.");
        }
    }

    private void validarRubro(String rubro) {
        if (rubro == null || rubro.trim().isEmpty()) {
            throw new IllegalArgumentException("El rubro no puede estar vacío.");
        }
    }

    public void archivar() {
        this.estado = FerianteEstado.ARCHIVADO;
        this.fechaArchivado = LocalDate.now();
    }
}