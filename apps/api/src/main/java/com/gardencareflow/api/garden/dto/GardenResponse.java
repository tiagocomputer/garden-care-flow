package com.gardencareflow.api.garden.dto;

import com.gardencareflow.api.garden.Garden;
import com.gardencareflow.api.garden.GardenType;

import java.time.Instant;
import java.util.UUID;

public record GardenResponse(
        UUID id,
        String name,
        String location,
        GardenType type,
        Instant createdAt
) {
    public static GardenResponse from(Garden garden) {
        return new GardenResponse(garden.getId(), garden.getName(), garden.getLocation(),
                garden.getType(), garden.getCreatedAt());
    }
}
