package com.gardencareflow.api.notification;

import java.util.Map;
import java.util.UUID;

public record PushMessage(
        UUID userId,
        String title,
        String body,
        Map<String, String> data
) {
}
