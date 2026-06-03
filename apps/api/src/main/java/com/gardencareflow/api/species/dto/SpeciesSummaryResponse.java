package com.gardencareflow.api.species.dto;

import com.gardencareflow.api.species.PlantSpecies;

import java.util.UUID;

public record SpeciesSummaryResponse(
        UUID id,
        String commonName,
        String scientificName,
        int wateringsPerWeek,
        int avgHarvestDays,
        boolean needsTransplant
) {
    public static SpeciesSummaryResponse from(PlantSpecies s) {
        return new SpeciesSummaryResponse(s.getId(), s.getCommonName(), s.getScientificName(),
                s.getWateringsPerWeek(), s.getAvgHarvestDays(), s.isNeedsTransplant());
    }
}
