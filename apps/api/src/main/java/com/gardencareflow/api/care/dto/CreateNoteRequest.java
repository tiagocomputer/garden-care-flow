package com.gardencareflow.api.care.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateNoteRequest(
        @NotBlank String title,
        String content
) {
}
