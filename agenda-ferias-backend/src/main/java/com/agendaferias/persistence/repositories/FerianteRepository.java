package com.agendaferias.persistence.repositories;

import com.agendaferias.domain.entities.Feriante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FerianteRepository extends JpaRepository<Feriante, Long> {
}