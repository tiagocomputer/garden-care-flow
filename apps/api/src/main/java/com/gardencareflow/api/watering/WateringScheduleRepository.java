package com.gardencareflow.api.watering;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WateringScheduleRepository extends JpaRepository<WateringSchedule, UUID> {
    Optional<WateringSchedule> findByPlantInstanceId(UUID plantInstanceId);
}
