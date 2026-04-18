package com.agendaferias.api.dtos;

/**
 * DTO para recibir los datos al crear o editar un feriante.
 * Todos los campos son públicos para facilitar el acceso (sin Lombok).
 */
public class CrearFerianteRequest {
    public String nombre;
    public String apellido;
    public String telefono;
    public String rubro; // nuevo campo
}