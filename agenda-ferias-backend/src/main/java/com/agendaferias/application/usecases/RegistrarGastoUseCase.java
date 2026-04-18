package com.agendaferias.application.usecases;

import com.agendaferias.domain.entities.Feria;
import com.agendaferias.domain.entities.RegistroFinanciero;
import com.agendaferias.domain.enums.TipoPeriodo;
import com.agendaferias.domain.enums.TipoRegistroFinanciero;
import com.agendaferias.persistence.repositories.FeriaRepository;
import com.agendaferias.persistence.repositories.RegistroFinancieroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class RegistrarGastoUseCase {

    private final FeriaRepository feriaRepository;
    private final RegistroFinancieroRepository registroRepository;

    public RegistrarGastoUseCase(FeriaRepository feriaRepository,
                                 RegistroFinancieroRepository registroRepository) {
        this.feriaRepository = feriaRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional
    public RegistroFinanciero ejecutar(Long feriaId, String concepto, BigDecimal monto,
                                        TipoPeriodo tipoPeriodo, LocalDate fechaInicio, LocalDate fechaFin) {
        Feria feria = feriaRepository.findById(feriaId)
                .orElseThrow(() -> new IllegalArgumentException("Feria no encontrada"));

        RegistroFinanciero registro = new RegistroFinanciero(
                feria,
                TipoRegistroFinanciero.GASTO,
                concepto,
                monto,
                tipoPeriodo,
                fechaInicio,
                fechaFin
        );
        return registroRepository.save(registro);
    }
}