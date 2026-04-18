package com.agendaferias.persistence.repositories;

import com.agendaferias.domain.entities.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AsignacionRepository extends JpaRepository<Asignacion, Long> {

    List<Asignacion> findByFeriaId(Long feriaId);

    List<Asignacion> findByFerianteId(Long ferianteId);

    // Verificar si existe al menos una asignación para una feria
    boolean existsByFeriaId(Long feriaId);

    // Verificar si existe al menos una asignación para un feriante
    boolean existsByFerianteId(Long ferianteId);

    @Query("SELECT a FROM Asignacion a WHERE a.feria.id = :feriaId AND a.estado = 'ACTIVA' " +
           "AND a.fechaInicio <= :fecha AND (a.fechaFin IS NULL OR a.fechaFin >= :fecha)")
    List<Asignacion> findActivasByFeriaAndFecha(@Param("feriaId") Long feriaId, @Param("fecha") LocalDate fecha);

    @Query("SELECT COUNT(DISTINCT a.puestoNumero) FROM Asignacion a " +
           "WHERE a.feria.id = :feriaId AND a.estado = 'ACTIVA' " +
           "AND a.fechaInicio <= :fecha AND (a.fechaFin IS NULL OR a.fechaFin >= :fecha) " +
           "AND NOT EXISTS (SELECT au FROM AsignacionAusencia au WHERE au.asignacion = a AND au.fecha = :fecha)")
    long countOcupadosByFeriaAndFecha(@Param("feriaId") Long feriaId, @Param("fecha") LocalDate fecha);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Asignacion a " +
           "WHERE a.feria.id = :feriaId AND a.puestoNumero = :puestoNumero AND a.estado = 'ACTIVA' " +
           "AND a.fechaInicio <= :fecha AND (a.fechaFin IS NULL OR a.fechaFin >= :fecha) " +
           "AND NOT EXISTS (SELECT au FROM AsignacionAusencia au WHERE au.asignacion = a AND au.fecha = :fecha)")
    boolean existsOcupadoEnFecha(@Param("feriaId") Long feriaId,
                                 @Param("puestoNumero") Integer puestoNumero,
                                 @Param("fecha") LocalDate fecha);

    @Query("SELECT DISTINCT a.fechaInicio FROM Asignacion a WHERE a.id = :asignacionId " +
           "AND a.fechaInicio BETWEEN :desde AND :hasta " +
           "AND a.estado = 'ACTIVA'")
    List<LocalDate> findFechasOcupadasEnRango(@Param("asignacionId") Long asignacionId,
                                              @Param("desde") LocalDate desde,
                                              @Param("hasta") LocalDate hasta);
}