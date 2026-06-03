package com.gardencareflow.api.garden;

import com.gardencareflow.api.garden.dto.CreateGardenRequest;
import com.gardencareflow.api.garden.dto.GardenResponse;
import com.gardencareflow.api.garden.dto.UpdateGardenRequest;
import com.gardencareflow.api.security.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/gardens")
@Tag(name = "Hortas")
public class GardenController {

    private final GardenService gardenService;

    public GardenController(GardenService gardenService) {
        this.gardenService = gardenService;
    }

    @GetMapping
    public List<GardenResponse> list() {
        return gardenService.list(SecurityUtils.currentUserId());
    }

    @PostMapping
    public ResponseEntity<GardenResponse> create(@Valid @RequestBody CreateGardenRequest request) {
        GardenResponse created = gardenService.create(SecurityUtils.currentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public GardenResponse get(@PathVariable UUID id) {
        return gardenService.get(SecurityUtils.currentUserId(), id);
    }

    @PatchMapping("/{id}")
    public GardenResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateGardenRequest request) {
        return gardenService.update(SecurityUtils.currentUserId(), id, request);
    }
}
