package com.gardencareflow.api.care.dto;

import com.gardencareflow.api.care.PestIssue;

import java.time.Instant;
import java.util.UUID;

public record PestIssueResponse(
        UUID id,
        UUID plantInstanceId,
        Instant occurredAt,
        String description,
        String pestType,
        String actionTaken
) {
    public static PestIssueResponse from(PestIssue issue) {
        return new PestIssueResponse(issue.getId(), issue.getPlantInstance().getId(),
                issue.getOccurredAt(), issue.getDescription(), issue.getPestType(), issue.getActionTaken());
    }
}
