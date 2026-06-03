package com.gardencareflow.api.species;

import com.gardencareflow.api.species.dto.SoilPreparationResponse;
import com.gardencareflow.api.species.dto.SpeciesResponse;
import com.gardencareflow.api.species.dto.SpeciesSummaryResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/plant-species")
@Tag(name = "Espécies de planta")
public class PlantSpeciesController {

    private final PlantSpeciesService service;

    public PlantSpeciesController(PlantSpeciesService service) {
        this.service = service;
    }

    @GetMapping
    public List<SpeciesSummaryResponse> list(@RequestParam(required = false) String search) {
        return service.list(search);
    }

    @GetMapping("/{id}")
    public SpeciesResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @GetMapping("/{id}/soil-preparation")
    public SoilPreparationResponse soilPreparation(@PathVariable UUID id) {
        return service.getSoilPreparation(id);
    }
}
