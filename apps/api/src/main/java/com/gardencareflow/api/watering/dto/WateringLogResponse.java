package com.gardencareflow.api.watering.dto;

import com.gardencareflow.api.watering.WateringLog;

import java.time.Instant;
import java.util.UUID;

public record WateringLogResponse(
        UUID id,
        UUID plantInstanceId,
        Instant wateredAt,
        Integer amountMl,
        String notes
) {
    public static WateringLogResponse from(WateringLog logEntry) {
        return new WateringLogResponse(logEntry.getId(), logEntry.getPlantInstance().getId(),
                logEntry.getWateredAt(), logEntry.getAmountMl(), logEntry.getNotes());
    }
}
