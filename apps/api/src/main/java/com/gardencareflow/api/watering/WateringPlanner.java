package com.gardencareflow.api.watering;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Regras puras de cálculo da agenda de rega (sem efeitos colaterais). */
@Component
public class WateringPlanner {

    /** Converte "regas por semana" em um intervalo de dias arredondado (mínimo 1). */
    public int defaultFrequencyDays(int wateringsPerWeek) {
        if (wateringsPerWeek <= 0) {
            return 7;
        }
        return Math.max(1, Math.round(7f / wateringsPerWeek));
    }

    /** Próximo horário de rega: baseDate + frequência, no horário preferido, no fuso do usuário. */
    public Instant nextTrigger(LocalDate baseDate, int frequencyDays, java.time.LocalTime preferredTime, ZoneId zone) {
        return baseDate.plusDays(frequencyDays)
                .atTime(preferredTime)
                .atZone(zone)
                .toInstant();
    }
}
