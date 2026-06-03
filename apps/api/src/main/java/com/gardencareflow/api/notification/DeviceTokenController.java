package com.gardencareflow.api.notification;

import com.gardencareflow.api.notification.dto.RegisterDeviceTokenRequest;
import com.gardencareflow.api.security.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/notifications/device-tokens")
@Tag(name = "Notificações")
public class DeviceTokenController {

    private final DeviceTokenService deviceTokenService;

    public DeviceTokenController(DeviceTokenService deviceTokenService) {
        this.deviceTokenService = deviceTokenService;
    }

    @PostMapping
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterDeviceTokenRequest request) {
        deviceTokenService.register(SecurityUtils.currentUserId(), request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
