package com.gardencareflow.api.species;

import com.gardencareflow.api.common.NotFoundException;
import com.gardencareflow.api.species.dto.SoilPreparationResponse;
import com.gardencareflow.api.species.dto.SpeciesResponse;
import com.gardencareflow.api.species.dto.SpeciesSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
public class PlantSpeciesService {

    private final PlantSpeciesRepository repository;

    public PlantSpeciesService(PlantSpeciesRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SpeciesSummaryResponse> list(String search) {
        List<PlantSpecies> species = StringUtils.hasText(search)
                ? repository.findByCommonNameContainingIgnoreCaseOrderByCommonNameAsc(search.trim())
                : repository.findAllByOrderByCommonNameAsc();
        return species.stream().map(SpeciesSummaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SpeciesResponse get(UUID id) {
        return SpeciesResponse.from(require(id));
    }

    @Transactional(readOnly = true)
    public SoilPreparationResponse getSoilPreparation(UUID id) {
        return SoilPreparationResponse.from(require(id));
    }

    public PlantSpecies require(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Espécie não encontrada"));
    }
}
