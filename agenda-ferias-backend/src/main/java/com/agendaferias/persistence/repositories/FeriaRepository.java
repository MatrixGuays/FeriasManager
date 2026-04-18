package com.agendaferias.persistence.repositories;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.enums.FeriaEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeriaRepository extends JpaRepository<Feria, Long> {
    Optional<Feria> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);

    // Método para obtener solo ferias activas (usado en módulos operativos)
    List<Feria> findByEstado(FeriaEstado estado);
}