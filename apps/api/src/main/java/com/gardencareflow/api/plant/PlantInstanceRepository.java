package com.gardencareflow.api.plant;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlantInstanceRepository extends JpaRepository<PlantInstance, UUID> {

    @EntityGraph(attributePaths = {"species", "garden"})
    List<PlantInstance> findByUserIdOrderByCreatedAtDesc(UUID userId);

    @EntityGraph(attributePaths = {"species", "garden"})
    List<PlantInstance> findByGardenIdAndUserIdOrderByCreatedAtDesc(UUID gardenId, UUID userId);

    @EntityGraph(attributePaths = {"species", "garden"})
    Optional<PlantInstance> findByIdAndUserId(UUID id, UUID userId);
}
