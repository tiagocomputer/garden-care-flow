package com.gardencareflow.api.plant.dto;

import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.plant.PlantStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Item da home: dados leves + badges de rega. */
public record PlantSummaryResponse(
        UUID id,
        String nickname,
        UUID gardenId,
        UUID speciesId,
        String speciesCommonName,
        PlantStatus status,
        LocalDate plantingDate,
        LocalDate expectedHarvestDate,
        Instant lastWateredAt,
        Instant nextWateringAt
) {
    public static PlantSummaryResponse from(PlantInstance p, Instant lastWateredAt, Instant nextWateringAt) {
        return new PlantSummaryResponse(
                p.getId(), p.getNickname(), p.getGarden().getId(),
                p.getSpecies().getId(), p.getSpecies().getCommonName(),
                p.getStatus(), p.getPlantingDate(), p.getExpectedHarvestDate(),
                lastWateredAt, nextWateringAt);
    }
}
