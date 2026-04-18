package com.agendaferias.application.usecases;

import com.agendaferias.api.dtos.PuestoEstado;
import com.agendaferias.domain.entities.*;
import com.agendaferias.domain.enums.DiaSemana;
import com.agendaferias.persistence.repositories.AsignacionRepository;
import com.agendaferias.persistence.repositories.FeriaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ObtenerPuestosFeriaUseCase {

    private final FeriaRepository feriaRepository;
    private final AsignacionRepository asignacionRepository;

    public ObtenerPuestosFeriaUseCase(FeriaRepository feriaRepository,
                                      AsignacionRepository asignacionRepository) {
        this.feriaRepository = feriaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    /**
     * Devuelve el estado de los puestos para un día de la semana.
     * Incluye el nombre del feriante si está ocupado.
     */
    public List<PuestoEstado> ejecutar(Long feriaId, DiaSemana dia) {
        Feria feria = feriaRepository.findById(feriaId)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));

        // Calcular la fecha de referencia (próxima ocurrencia del día)
        LocalDate fechaReferencia;
        if (dia != null) {
            fechaReferencia = calcularProximaFecha(dia);
        } else {
            fechaReferencia = LocalDate.now();
        }

        FeriaConfiguracion config = feria.getConfiguracionVigente(fechaReferencia);
        if (config == null) {
            throw new IllegalArgumentException("No hay configuración vigente para esa fecha");
        }

        // Obtener asignaciones activas que ocupan el puesto en esa fecha
        List<Asignacion> asignaciones = asignacionRepository.findActivasByFeriaAndFecha(feriaId, fechaReferencia);
        List<Asignacion> asignacionesEnFecha = asignaciones.stream()
                .filter(a -> a.estaOcupadoEnFecha(fechaReferencia))
                .collect(Collectors.toList());

        // Mapa para búsqueda rápida por número de puesto
        Map<Integer, Asignacion> asignacionPorPuesto = asignacionesEnFecha.stream()
                .collect(Collectors.toMap(Asignacion::getPuestoNumero, a -> a));

        // Construir lista de puestos
        List<PuestoEstado> puestos = new ArrayList<>();
        int puestoNumero = 1;
        for (Categoria cat : config.getCategorias()) {
            for (int i = 0; i < cat.getPuestosAsignados(); i++) {
                int numero = puestoNumero++;
                boolean ocupado = asignacionPorPuesto.containsKey(numero);
                Long asignacionId = null;
                String ferianteNombre = null;
                if (ocupado) {
                    Asignacion a = asignacionPorPuesto.get(numero);
                    asignacionId = a.getId();
                    ferianteNombre = a.getFeriante().getNombre() + " " + a.getFeriante().getApellido();
                }
                puestos.add(new PuestoEstado(numero, cat.getNombre(), ocupado, asignacionId, ferianteNombre));
            }
        }
        return puestos;
    }

    private LocalDate calcularProximaFecha(DiaSemana dia) {
        LocalDate hoy = LocalDate.now();
        int target = dia.ordinal(); // 0 = DOMINGO, 1 = LUNES, ...
        int current = hoy.getDayOfWeek().getValue() % 7; // 0 = domingo
        int daysToAdd = (target - current + 7) % 7;
        if (daysToAdd == 0) {
            return hoy;
        } else {
            return hoy.plusDays(daysToAdd);
        }
    }
}