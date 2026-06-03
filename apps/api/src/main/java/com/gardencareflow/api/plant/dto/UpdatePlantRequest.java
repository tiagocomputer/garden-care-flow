package com.gardencareflow.api.plant.dto;

import com.gardencareflow.api.plant.PlantStatus;

/** Campos opcionais; apenas os não nulos são aplicados. */
public record UpdatePlantRequest(
        String nickname,
        PlantStatus status,
        Boolean needsTransplant
) {
}
