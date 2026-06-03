package com.gardencareflow.api.care.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record CreatePestIssueRequest(
        Instant occurredAt,
        @NotBlank String description,
        String pestType,
        String actionTaken
) {
}
