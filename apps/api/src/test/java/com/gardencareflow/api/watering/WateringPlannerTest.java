package com.gardencareflow.api.watering;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class WateringPlannerTest {

    private final WateringPlanner planner = new WateringPlanner();

    @Test
    void convertsWateringsPerWeekIntoDayInterval() {
        assertThat(planner.defaultFrequencyDays(7)).isEqualTo(1);
        assertThat(planner.defaultFrequencyDays(3)).isEqualTo(2); // 7/3 = 2.33 -> 2
        assertThat(planner.defaultFrequencyDays(2)).isEqualTo(4); // 7/2 = 3.5 -> 4
        assertThat(planner.defaultFrequencyDays(1)).isEqualTo(7);
    }

    @Test
    void fallsBackToWeeklyWhenFrequencyIsInvalid() {
        assertThat(planner.defaultFrequencyDays(0)).isEqualTo(7);
        assertThat(planner.defaultFrequencyDays(-3)).isEqualTo(7);
    }

    @Test
    void nextTriggerIsBaseDatePlusFrequencyAtPreferredTime() {
        ZoneId zone = ZoneId.of("America/Sao_Paulo");
        LocalDate base = LocalDate.of(2026, 6, 3);

        Instant next = planner.nextTrigger(base, 2, LocalTime.of(8, 0), zone);

        Instant expected = LocalDate.of(2026, 6, 5).atTime(8, 0).atZone(zone).toInstant();
        assertThat(next).isEqualTo(expected);
    }
}
