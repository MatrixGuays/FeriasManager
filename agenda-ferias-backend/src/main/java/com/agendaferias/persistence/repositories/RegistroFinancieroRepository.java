package com.agendaferias.persistence.repositories;

import com.agendaferias.domain.entities.RegistroFinanciero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RegistroFinancieroRepository extends JpaRepository<RegistroFinanciero, Long> {

    @Query("SELECT r FROM RegistroFinanciero r WHERE r.feria.id IN :feriaIds " +
           "AND r.activo = true " +
           "AND r.fechaInicio <= :hasta " +
           "AND (r.fechaFin IS NULL OR r.fechaFin >= :desde)")
    List<RegistroFinanciero> findActivosEnRango(@Param("feriaIds") List<Long> feriaIds,
                                                  @Param("desde") LocalDate desde,
                                                  @Param("hasta") LocalDate hasta);

    List<RegistroFinanciero> findByFeriaId(Long feriaId);
}