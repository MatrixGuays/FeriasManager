package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.FeriaConfiguracion;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.FeriaEstado;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProyectarCalendarioUseCase {

    private final FeriaRepository feriaRepository;
    private final AsignacionRepository asignacionRepository;

    public ProyectarCalendarioUseCase(FeriaRepository feriaRepository,
                                      AsignacionRepository asignacionRepository) {
        this.feriaRepository = feriaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional(readOnly = true)
    public Map<LocalDate, EstadoDia> ejecutar(int anio, int mes) {
        Map<LocalDate, EstadoDia> resultado = new HashMap<>();
        // Solo ferias activas
        List<Feria> ferias = feriaRepository.findAll().stream()
                .filter(f -> f.getEstado() == FeriaEstado.ACTIVA)
                .collect(Collectors.toList());

        LocalDate primerDia = LocalDate.of(anio, mes, 1);
        int diasMes = primerDia.lengthOfMonth();

        for (int i = 0; i < diasMes; i++) {
            LocalDate fecha = primerDia.plusDays(i);
            EstadoDia estado = new EstadoDia();
            estado.hayFeria = false;
            estado.puestosTotales = 0;
            estado.puestosOcupados = 0;
            estado.puestosLibres = 0;
            estado.hayAusencias = false;
            estado.hayAdvertenciasRubro = false;

            for (Feria feria : ferias) {
                if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fecha.getDayOfWeek()))) {
                    FeriaConfiguracion config = feria.getConfiguracionVigente(fecha);
                    if (config != null) {
                        estado.hayFeria = true;
                        estado.puestosTotales += config.getTotalPuestos();

                        long ocupados = asignacionRepository.countOcupadosByFeriaAndFecha(feria.getId(), fecha);
                        estado.puestosOcupados += ocupados;

                        // Verificar advertencias de rubro duplicado
                        List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feria.getId(), fecha);
                        if (tieneRubroDuplicado(asignaciones, fecha)) {
                            estado.hayAdvertenciasRubro = true;
                        }
                    }
                }
            }
            estado.puestosLibres = estado.puestosTotales - estado.puestosOcupados;
            resultado.put(fecha, estado);
        }
        return resultado;
    }

    private boolean tieneRubroDuplicado(List<Asignacion> asignaciones, LocalDate fecha) {
        // Filtrar las que están ocupadas en esa fecha
        List<Asignacion> ocupadas = asignaciones.stream()
                .filter(a -> a.estaOcupadoEnFecha(fecha))
                .collect(Collectors.toList());
        Map<String, Long> countPorRubro = ocupadas.stream()
                .map(a -> a.getFeriante().getRubro())
                .collect(Collectors.groupingBy(rubro -> rubro, Collectors.counting()));
        return countPorRubro.values().stream().anyMatch(count -> count > 1);
    }

    private DiaSemana mapToDiaSemana(java.time.DayOfWeek day) {
        switch (day) {
            case SUNDAY: return DiaSemana.DOMINGO;
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            default: throw new IllegalArgumentException();
        }
    }

    public static class EstadoDia {
        public boolean hayFeria;
        public int puestosTotales;
        public long puestosOcupados;
        public long puestosLibres;
        public boolean hayAusencias;
        public boolean hayAdvertenciasRubro;
    }
}