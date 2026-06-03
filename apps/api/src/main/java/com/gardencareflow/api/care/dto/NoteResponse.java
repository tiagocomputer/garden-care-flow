package com.gardencareflow.api.care.dto;

import com.gardencareflow.api.care.Note;

import java.time.Instant;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        UUID plantInstanceId,
        String title,
        String content,
        Instant createdAt
) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getId(), note.getPlantInstance().getId(),
                note.getTitle(), note.getContent(), note.getCreatedAt());
    }
}
