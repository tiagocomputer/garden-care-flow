package com.gardencareflow.api.plant.dto;

import com.gardencareflow.api.plant.PlantOrigin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.UUID;

public record CreatePlantRequest(
        @NotNull UUID gardenId,
        @NotNull UUID speciesId,
        String nickname,
        @NotNull @PastOrPresent LocalDate plantingDate,
        @NotNull PlantOrigin origin,
        Boolean needsTransplant
) {
}
