package com.gardencareflow.api.notification.dto;

import com.gardencareflow.api.notification.DeviceToken.DevicePlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDeviceTokenRequest(
        @NotBlank String token,
        @NotNull DevicePlatform platform
) {
}
