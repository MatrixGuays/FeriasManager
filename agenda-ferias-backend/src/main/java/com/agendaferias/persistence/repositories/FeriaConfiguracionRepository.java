package com.agendaferias.persistence.repositories;

import com.agendaferias.domain.entities.FeriaConfiguracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeriaConfiguracionRepository extends JpaRepository<FeriaConfiguracion, Long> {
    // Verificar si existe al menos una configuración para una feria
    boolean existsByFeriaId(Long feriaId);
}