package com.gardencareflow.api.species.dto;

import com.gardencareflow.api.species.PlantSpecies;

import java.util.UUID;

public record SpeciesResponse(
        UUID id,
        String commonName,
        String scientificName,
        String idealSoilType,
        Double phMin,
        Double phMax,
        Double plantingDepthCm,
        Double spacingCm,
        int wateringsPerWeek,
        int avgGerminationDays,
        int avgHarvestDays,
        boolean needsTransplant,
        Integer transplantOffsetDays,
        String transplantInstructions,
        String pestTips,
        String fertilizingTips,
        String soilPreparationSteps
) {
    public static SpeciesResponse from(PlantSpecies s) {
        return new SpeciesResponse(
                s.getId(), s.getCommonName(), s.getScientificName(), s.getIdealSoilType(),
                s.getPhMin(), s.getPhMax(), s.getPlantingDepthCm(), s.getSpacingCm(),
                s.getWateringsPerWeek(), s.getAvgGerminationDays(), s.getAvgHarvestDays(),
                s.isNeedsTransplant(), s.getTransplantOffsetDays(), s.getTransplantInstructions(),
                s.getPestTips(), s.getFertilizingTips(), s.getSoilPreparationSteps());
    }
}
