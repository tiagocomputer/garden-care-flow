package com.gardencareflow.api.plant.dto;

import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.plant.PlantOrigin;
import com.gardencareflow.api.plant.PlantStatus;
import com.gardencareflow.api.watering.WateringSchedule;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Visão completa da planta (aba "Resumo" + dados de rega). */
public record PlantDetailResponse(
        UUID id,
        String nickname,
        UUID gardenId,
        String gardenName,
        UUID speciesId,
        String speciesCommonName,
        LocalDate plantingDate,
        PlantOrigin origin,
        LocalDate expectedGerminationDate,
        LocalDate expectedHarvestDate,
        LocalDate expectedTransplantDate,
        boolean needsTransplant,
        PlantStatus status,
        Integer wateringFrequencyDays,
        LocalTime wateringPreferredTime,
        Boolean wateringActive,
        Instant lastWateredAt,
        Instant nextWateringAt,
        Instant createdAt
) {
    public static PlantDetailResponse from(PlantInstance p, WateringSchedule schedule,
                                           Instant lastWateredAt, Instant nextWateringAt) {
        return new PlantDetailResponse(
                p.getId(), p.getNickname(), p.getGarden().getId(), p.getGarden().getName(),
                p.getSpecies().getId(), p.getSpecies().getCommonName(),
                p.getPlantingDate(), p.getOrigin(), p.getExpectedGerminationDate(),
                p.getExpectedHarvestDate(), p.getExpectedTransplantDate(),
                p.isNeedsTransplant(), p.getStatus(),
                schedule != null ? schedule.getFrequencyDays() : null,
                schedule != null ? schedule.getPreferredTime() : null,
                schedule != null ? schedule.isActive() : null,
                lastWateredAt, nextWateringAt, p.getCreatedAt());
    }
}
