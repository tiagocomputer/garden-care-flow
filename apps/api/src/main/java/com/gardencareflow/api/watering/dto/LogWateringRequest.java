package com.gardencareflow.api.watering.dto;

import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.UUID;

public record LogWateringRequest(
        Instant wateredAt,
        @Positive Integer amountMl,
        String notes,
        UUID clientId
) {
}
