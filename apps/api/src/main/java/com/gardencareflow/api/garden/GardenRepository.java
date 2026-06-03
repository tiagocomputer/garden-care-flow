package com.gardencareflow.api.garden;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GardenRepository extends JpaRepository<Garden, UUID> {
    List<Garden> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Garden> findByIdAndUserId(UUID id, UUID userId);
}
