package com.agendaferias.application.usecases;

import com.agendaferias.api.dtos.ResumenFinancieroResponse;
import com.agendaferias.domain.entities.Asignacion;
import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.RegistroFinanciero;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import com.agendaferias.persistence.repositories.RegistroFinancieroRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ObtenerResumenFinancieroUseCase {

    private final FeriaRepository feriaRepository;
    private final AsignacionRepository asignacionRepository;
    private final RegistroFinancieroRepository registroRepository;

    public ObtenerResumenFinancieroUseCase(FeriaRepository feriaRepository,
                                           AsignacionRepository asignacionRepository,
                                           RegistroFinancieroRepository registroRepository) {
        this.feriaRepository = feriaRepository;
        this.asignacionRepository = asignacionRepository;
        this.registroRepository = registroRepository;
    }

    public ResumenFinancieroResponse ejecutar(List<Long> feriaIds, LocalDate desde, LocalDate hasta) {

        BigDecimal ingresosAutomaticos = BigDecimal.ZERO;
        BigDecimal ingresosManuales = BigDecimal.ZERO;
        BigDecimal gastos = BigDecimal.ZERO;

        // 1. Ingresos automáticos por asignaciones
        for (Long feriaId : feriaIds) {
            Feria feria = feriaRepository.findById(feriaId).orElse(null);
            if (feria == null) continue;

            LocalDate fecha = desde;
            while (!fecha.isAfter(hasta)) {
                if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fecha.getDayOfWeek()))) {
                    List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feriaId, fecha);
                    for (Asignacion a : asignaciones) {
                        if (a.estaOcupadoEnFecha(fecha)) {
                            ingresosAutomaticos = ingresosAutomaticos.add(a.getCategoria().getPrecio());
                        }
                    }
                }
                fecha = fecha.plusDays(1);
            }
        }

        // 2. Registros manuales activos
        List<RegistroFinanciero> registros = registroRepository.findActivosEnRango(feriaIds, desde, hasta);

        for (RegistroFinanciero r : registros) {
            BigDecimal montoPorOcurrencia = r.getMonto();
            LocalDate inicio = r.getFechaInicio().isBefore(desde) ? desde : r.getFechaInicio();
            LocalDate fin = (r.getFechaFin() == null || r.getFechaFin().isAfter(hasta)) ? hasta : r.getFechaFin();

            // Caso UNICO (fechaInicio == fechaFin)
            if (r.getTipoPeriodo() == TipoPeriodo.UNICO) {
                LocalDate fechaUnica = r.getFechaInicio();
                if (!fechaUnica.isBefore(desde) && !fechaUnica.isAfter(hasta)) {
                    Feria feria = r.getFeria();
                    if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fechaUnica.getDayOfWeek()))) {
                        if (r.getTipo() == TipoRegistroFinanciero.INGRESO) {
                            ingresosManuales = ingresosManuales.add(montoPorOcurrencia);
                        } else {
                            gastos = gastos.add(montoPorOcurrencia);
                        }
                    }
                }
                continue;
            }

            // Recurrencia
            if (r.getTipoPeriodo() == TipoPeriodo.DIARIO) {
                LocalDate fecha = inicio;
                while (!fecha.isAfter(fin)) {
                    Feria feria = r.getFeria();
                    if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fecha.getDayOfWeek()))) {
                        if (r.getTipo() == TipoRegistroFinanciero.INGRESO) {
                            ingresosManuales = ingresosManuales.add(montoPorOcurrencia);
                        } else {
                            gastos = gastos.add(montoPorOcurrencia);
                        }
                    }
                    fecha = fecha.plusDays(1);
                }
            } else if (r.getTipoPeriodo() == TipoPeriodo.SEMANAL) {
                LocalDate fecha = inicio;
                while (!fecha.isAfter(fin)) {
                    if (fecha.getDayOfWeek() == r.getFechaInicio().getDayOfWeek()) {
                        Feria feria = r.getFeria();
                        if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fecha.getDayOfWeek()))) {
                            if (r.getTipo() == TipoRegistroFinanciero.INGRESO) {
                                ingresosManuales = ingresosManuales.add(montoPorOcurrencia);
                            } else {
                                gastos = gastos.add(montoPorOcurrencia);
                            }
                        }
                        fecha = fecha.plusWeeks(1);
                    } else {
                        fecha = fecha.plusDays(1);
                    }
                }
            } else if (r.getTipoPeriodo() == TipoPeriodo.MENSUAL) {
                LocalDate fecha = inicio;
                while (!fecha.isAfter(fin)) {
                    if (fecha.getDayOfMonth() == r.getFechaInicio().getDayOfMonth()) {
                        Feria feria = r.getFeria();
                        if (feria.getDiasFuncionamiento().contains(mapToDiaSemana(fecha.getDayOfWeek()))) {
                            if (r.getTipo() == TipoRegistroFinanciero.INGRESO) {
                                ingresosManuales = ingresosManuales.add(montoPorOcurrencia);
                            } else {
                                gastos = gastos.add(montoPorOcurrencia);
                            }
                        }
                        fecha = fecha.plusMonths(1);
                    } else {
                        fecha = fecha.plusDays(1);
                    }
                }
            }
        }

        BigDecimal resultadoNeto = ingresosAutomaticos.add(ingresosManuales).subtract(gastos);
        return new ResumenFinancieroResponse(ingresosAutomaticos, ingresosManuales, gastos, resultadoNeto);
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
}