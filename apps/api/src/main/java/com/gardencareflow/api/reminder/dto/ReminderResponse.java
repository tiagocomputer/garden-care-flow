package com.gardencareflow.api.reminder.dto;

import com.gardencareflow.api.reminder.Reminder;
import com.gardencareflow.api.reminder.ReminderStatus;
import com.gardencareflow.api.reminder.ReminderType;

import java.time.Instant;
import java.util.UUID;

public record ReminderResponse(
        UUID id,
        ReminderType type,
        UUID plantInstanceId,
        Instant triggerAt,
        ReminderStatus status,
        boolean recurring,
        String recurrenceRule
) {
    public static ReminderResponse from(Reminder r) {
        UUID plantId = r.getPlantInstance() != null ? r.getPlantInstance().getId() : null;
        return new ReminderResponse(r.getId(), r.getType(), plantId, r.getTriggerAt(),
                r.getStatus(), r.isRecurring(), r.getRecurrenceRule());
    }
}
