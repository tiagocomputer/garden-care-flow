package com.gardencareflow.api.watering;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WateringLogRepository extends JpaRepository<WateringLog, UUID> {
    List<WateringLog> findByPlantInstanceIdOrderByWateredAtDesc(UUID plantInstanceId);
    Optional<WateringLog> findByUserIdAndClientId(UUID userId, UUID clientId);
    Optional<WateringLog> findFirstByPlantInstanceIdOrderByWateredAtDesc(UUID plantInstanceId);
}
