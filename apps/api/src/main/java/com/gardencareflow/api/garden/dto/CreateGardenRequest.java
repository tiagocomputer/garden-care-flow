package com.gardencareflow.api.garden.dto;

import com.gardencareflow.api.garden.GardenType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateGardenRequest(
        @NotBlank String name,
        String location,
        @NotNull GardenType type
) {
}
