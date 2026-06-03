package com.gardencareflow.api.watering;

import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.plant.PlantInstanceService;
import com.gardencareflow.api.reminder.ReminderService;
import com.gardencareflow.api.watering.dto.LogWateringRequest;
import com.gardencareflow.api.watering.dto.WateringLogResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class WateringService {

    private static final Logger log = LoggerFactory.getLogger(WateringService.class);

    private final PlantInstanceService plantService;
    private final WateringLogRepository wateringLogRepository;
    private final WateringScheduleRepository scheduleRepository;
    private final WateringPlanner wateringPlanner;
    private final ReminderService reminderService;

    public WateringService(PlantInstanceService plantService, WateringLogRepository wateringLogRepository,
                           WateringScheduleRepository scheduleRepository, WateringPlanner wateringPlanner,
                           ReminderService reminderService) {
        this.plantService = plantService;
        this.wateringLogRepository = wateringLogRepository;
        this.scheduleRepository = scheduleRepository;
        this.wateringPlanner = wateringPlanner;
        this.reminderService = reminderService;
    }

    @Transactional
    public WateringLogResponse log(UUID userId, UUID plantId, LogWateringRequest request) {
        PlantInstance plant = plantService.requireOwned(userId, plantId);

        // Idempotência: retries offline com o mesmo clientId não duplicam a rega.
        if (request.clientId() != null) {
            var existing = wateringLogRepository.findByUserIdAndClientId(userId, request.clientId());
            if (existing.isPresent()) {
                return WateringLogResponse.from(existing.get());
            }
        }

        WateringLog entry = new WateringLog();
        entry.setUser(plant.getUser());
        entry.setPlantInstance(plant);
        entry.setWateredAt(request.wateredAt() != null ? request.wateredAt() : Instant.now());
        entry.setAmountMl(request.amountMl());
        entry.setNotes(request.notes());
        entry.setClientId(request.clientId());
        wateringLogRepository.save(entry);

        recomputeNextWatering(plant);

        return WateringLogResponse.from(entry);
    }

    @Transactional(readOnly = true)
    public List<WateringLogResponse> list(UUID userId, UUID plantId) {
        plantService.requireOwned(userId, plantId);
        return wateringLogRepository.findByPlantInstanceIdOrderByWateredAtDesc(plantId).stream()
                .map(WateringLogResponse::from)
                .toList();
    }

    /** Após registrar a rega, reagenda o próximo lembrete com base na frequência configurada. */
    private void recomputeNextWatering(PlantInstance plant) {
        scheduleRepository.findByPlantInstanceId(plant.getId()).ifPresent(schedule -> {
            if (!schedule.isActive()) {
                return;
            }
            ZoneId zone = resolveZone(plant.getUser().getTimezone(), plant.getId());
            Instant next = wateringPlanner.nextTrigger(
                    LocalDate.now(zone), schedule.getFrequencyDays(), schedule.getPreferredTime(), zone);
            reminderService.upsertWateringReminder(plant, next, schedule.getFrequencyDays());
        });
    }

    private ZoneId resolveZone(String timezone, UUID plantId) {
        try {
            return ZoneId.of(timezone);
        } catch (Exception ex) {
            log.warn("Timezone inválido '{}' (planta {}), usando padrão do sistema", timezone, plantId);
            return ZoneId.systemDefault();
        }
    }
}
