package com.gardencareflow.api.auth.dto;

import com.gardencareflow.api.user.User;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String timezone,
        String locale
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getTimezone(), user.getLocale());
    }
}
