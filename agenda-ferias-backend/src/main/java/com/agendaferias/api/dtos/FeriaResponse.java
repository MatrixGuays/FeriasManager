package com.agendaferias.api.dtos;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.enums.FeriaEstado;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public class FeriaResponse {
    public final Long id;
    public final String nombre;
    public final Set<String> diasFuncionamiento;
    public final FeriaEstado estado;
    public final LocalDate fechaCreacion;
    public final LocalDate fechaArchivado;

    public FeriaResponse(Long id, String nombre, Set<String> diasFuncionamiento,
                         FeriaEstado estado, LocalDate fechaCreacion, LocalDate fechaArchivado) {
        this.id = id;
        this.nombre = nombre;
        this.diasFuncionamiento = diasFuncionamiento;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaArchivado = fechaArchivado;
    }

    public static FeriaResponse fromEntity(Feria feria) {
        return new FeriaResponse(
                feria.getId(),
                feria.getNombre(),
                feria.getDiasFuncionamiento().stream().map(Enum::name).collect(Collectors.toSet()),
                feria.getEstado(),
                feria.getFechaCreacion(),
                feria.getFechaArchivado()
        );
    }
}