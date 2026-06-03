package com.gardencareflow.api.species;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlantSpeciesRepository extends JpaRepository<PlantSpecies, UUID> {
    List<PlantSpecies> findByCommonNameContainingIgnoreCaseOrderByCommonNameAsc(String term);
    List<PlantSpecies> findAllByOrderByCommonNameAsc();
}
