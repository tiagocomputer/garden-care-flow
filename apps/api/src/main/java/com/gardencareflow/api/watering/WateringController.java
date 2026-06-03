package com.gardencareflow.api.watering;

import com.gardencareflow.api.security.SecurityUtils;
import com.gardencareflow.api.watering.dto.LogWateringRequest;
import com.gardencareflow.api.watering.dto.WateringLogResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/plants/{plantId}/waterings")
@Tag(name = "Regas")
public class WateringController {

    private final WateringService wateringService;

    public WateringController(WateringService wateringService) {
        this.wateringService = wateringService;
    }

    @GetMapping
    public List<WateringLogResponse> list(@PathVariable UUID plantId) {
        return wateringService.list(SecurityUtils.currentUserId(), plantId);
    }

    @PostMapping
    public ResponseEntity<WateringLogResponse> log(@PathVariable UUID plantId,
                                                   @Valid @RequestBody LogWateringRequest request) {
        WateringLogResponse created = wateringService.log(SecurityUtils.currentUserId(), plantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
