package com.gardencareflow.api.species.dto;

import com.gardencareflow.api.species.PlantSpecies;

import java.util.UUID;

/** Resposta do fluxo 3.1 (preparação do solo). */
public record SoilPreparationResponse(
        UUID speciesId,
        String commonName,
        String idealSoilType,
        Double phMin,
        Double phMax,
        Double plantingDepthCm,
        Double spacingCm,
        String steps
) {
    public static SoilPreparationResponse from(PlantSpecies s) {
        return new SoilPreparationResponse(s.getId(), s.getCommonName(), s.getIdealSoilType(),
                s.getPhMin(), s.getPhMax(), s.getPlantingDepthCm(), s.getSpacingCm(),
                s.getSoilPreparationSteps());
    }
}
