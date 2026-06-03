package com.gardencareflow.api.plant;

import com.gardencareflow.api.plant.dto.CreatePlantRequest;
import com.gardencareflow.api.plant.dto.PlantDetailResponse;
import com.gardencareflow.api.plant.dto.PlantSummaryResponse;
import com.gardencareflow.api.plant.dto.UpdatePlantRequest;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/plants")
@Tag(name = "Plantas do usuário")
public class PlantInstanceController {

    private final PlantInstanceService plantService;

    public PlantInstanceController(PlantInstanceService plantService) {
        this.plantService = plantService;
    }

    @GetMapping
    public List<PlantSummaryResponse> list(@RequestParam(required = false) UUID gardenId) {
        return plantService.list(SecurityUtils.currentUserId(), gardenId);
    }

    @PostMapping
    public ResponseEntity<PlantDetailResponse> create(@Valid @RequestBody CreatePlantRequest request) {
        PlantDetailResponse created = plantService.create(SecurityUtils.currentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public PlantDetailResponse get(@PathVariable UUID id) {
        return plantService.get(SecurityUtils.currentUserId(), id);
    }

    @PatchMapping("/{id}")
    public PlantDetailResponse update(@PathVariable UUID id, @Valid @RequestBody UpdatePlantRequest request) {
        return plantService.update(SecurityUtils.currentUserId(), id, request);
    }
}
