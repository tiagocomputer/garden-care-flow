package com.gardencareflow.api.plant;

import com.gardencareflow.api.common.NotFoundException;
import com.gardencareflow.api.garden.Garden;
import com.gardencareflow.api.garden.GardenService;
import com.gardencareflow.api.plant.dto.CreatePlantRequest;
import com.gardencareflow.api.plant.dto.PlantDetailResponse;
import com.gardencareflow.api.plant.dto.PlantSummaryResponse;
import com.gardencareflow.api.plant.dto.UpdatePlantRequest;
import com.gardencareflow.api.reminder.Reminder;
import com.gardencareflow.api.reminder.ReminderRepository;
import com.gardencareflow.api.reminder.ReminderStatus;
import com.gardencareflow.api.reminder.ReminderService;
import com.gardencareflow.api.reminder.ReminderType;
import com.gardencareflow.api.species.PlantSpecies;
import com.gardencareflow.api.species.PlantSpeciesService;
import com.gardencareflow.api.user.User;
import com.gardencareflow.api.user.UserRepository;
import com.gardencareflow.api.watering.WateringLog;
import com.gardencareflow.api.watering.WateringLogRepository;
import com.gardencareflow.api.watering.WateringPlanner;
import com.gardencareflow.api.watering.WateringSchedule;
import com.gardencareflow.api.watering.WateringScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class PlantInstanceService {

    private static final Logger log = LoggerFactory.getLogger(PlantInstanceService.class);
    private static final LocalTime DEFAULT_WATERING_TIME = LocalTime.of(8, 0);

    private final PlantInstanceRepository plantRepository;
    private final GardenService gardenService;
    private final PlantSpeciesService speciesService;
    private final UserRepository userRepository;
    private final WateringScheduleRepository scheduleRepository;
    private final WateringLogRepository wateringLogRepository;
    private final ReminderRepository reminderRepository;
    private final WateringPlanner wateringPlanner;
    private final ReminderService reminderService;

    public PlantInstanceService(PlantInstanceRepository plantRepository, GardenService gardenService,
                                PlantSpeciesService speciesService, UserRepository userRepository,
                                WateringScheduleRepository scheduleRepository,
                                WateringLogRepository wateringLogRepository,
                                ReminderRepository reminderRepository, WateringPlanner wateringPlanner,
                                ReminderService reminderService) {
        this.plantRepository = plantRepository;
        this.gardenService = gardenService;
        this.speciesService = speciesService;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.wateringLogRepository = wateringLogRepository;
        this.reminderRepository = reminderRepository;
        this.wateringPlanner = wateringPlanner;
        this.reminderService = reminderService;
    }

    @Transactional
    public PlantDetailResponse create(UUID userId, CreatePlantRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        Garden garden = gardenService.requireOwned(userId, request.gardenId());
        PlantSpecies species = speciesService.require(request.speciesId());

        PlantInstance plant = new PlantInstance();
        plant.setUser(user);
        plant.setGarden(garden);
        plant.setSpecies(species);
        plant.setNickname(StringUtils.hasText(request.nickname()) ? request.nickname() : species.getCommonName());
        plant.setPlantingDate(request.plantingDate());
        plant.setOrigin(request.origin());
        plant.setNeedsTransplant(request.needsTransplant() != null
                ? request.needsTransplant() : species.isNeedsTransplant());
        applyComputedDates(plant, species);
        plant.setStatus(request.origin() == PlantOrigin.SEED ? PlantStatus.SEMEADA : PlantStatus.EM_CRESCIMENTO);
        plantRepository.save(plant);

        WateringSchedule schedule = new WateringSchedule();
        schedule.setPlantInstance(plant);
        schedule.setFrequencyDays(wateringPlanner.defaultFrequencyDays(species.getWateringsPerWeek()));
        schedule.setPreferredTime(DEFAULT_WATERING_TIME);
        schedule.setActive(true);
        scheduleRepository.save(schedule);

        scheduleInitialReminders(user, plant, schedule);

        return PlantDetailResponse.from(plant, schedule, null, nextWateringAt(plant.getId()));
    }

    @Transactional(readOnly = true)
    public List<PlantSummaryResponse> list(UUID userId, UUID gardenId) {
        List<PlantInstance> plants = gardenId != null
                ? plantRepository.findByGardenIdAndUserIdOrderByCreatedAtDesc(gardenId, userId)
                : plantRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return plants.stream()
                .map(p -> PlantSummaryResponse.from(p, lastWateredAt(p.getId()), nextWateringAt(p.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PlantDetailResponse get(UUID userId, UUID plantId) {
        PlantInstance plant = requireOwned(userId, plantId);
        WateringSchedule schedule = scheduleRepository.findByPlantInstanceId(plantId).orElse(null);
        return PlantDetailResponse.from(plant, schedule, lastWateredAt(plantId), nextWateringAt(plantId));
    }

    @Transactional
    public PlantDetailResponse update(UUID userId, UUID plantId, UpdatePlantRequest request) {
        PlantInstance plant = requireOwned(userId, plantId);
        if (StringUtils.hasText(request.nickname())) {
            plant.setNickname(request.nickname());
        }
        if (request.status() != null) {
            plant.setStatus(request.status());
        }
        if (request.needsTransplant() != null) {
            plant.setNeedsTransplant(request.needsTransplant());
        }
        plantRepository.save(plant);
        WateringSchedule schedule = scheduleRepository.findByPlantInstanceId(plantId).orElse(null);
        return PlantDetailResponse.from(plant, schedule, lastWateredAt(plantId), nextWateringAt(plantId));
    }

    public PlantInstance requireOwned(UUID userId, UUID plantId) {
        return plantRepository.findByIdAndUserId(plantId, userId)
                .orElseThrow(() -> new NotFoundException("Planta não encontrada"));
    }

    /** Calcula datas previstas de germinação, colheita e transplante a partir da espécie. */
    private void applyComputedDates(PlantInstance plant, PlantSpecies species) {
        LocalDate plantingDate = plant.getPlantingDate();

        if (plant.getOrigin() == PlantOrigin.SEED) {
            plant.setExpectedGerminationDate(plantingDate.plusDays(species.getAvgGerminationDays()));
            plant.setExpectedHarvestDate(plantingDate.plusDays(species.getAvgHarvestDays()));
        } else {
            // Mudas já germinaram: descontamos o tempo médio de germinação da colheita.
            plant.setExpectedGerminationDate(null);
            int harvestDays = Math.max(1, species.getAvgHarvestDays() - species.getAvgGerminationDays());
            plant.setExpectedHarvestDate(plantingDate.plusDays(harvestDays));
        }

        if (plant.isNeedsTransplant() && species.getTransplantOffsetDays() != null) {
            plant.setExpectedTransplantDate(plantingDate.plusDays(species.getTransplantOffsetDays()));
        } else {
            plant.setExpectedTransplantDate(null);
        }
    }

    private void scheduleInitialReminders(User user, PlantInstance plant, WateringSchedule schedule) {
        ZoneId zone = resolveZone(user);
        LocalDate today = LocalDate.now(zone);
        LocalDate base = plant.getPlantingDate().isAfter(today) ? plant.getPlantingDate() : today;

        Instant wateringTrigger = wateringPlanner.nextTrigger(
                base, schedule.getFrequencyDays(), schedule.getPreferredTime(), zone);
        reminderService.upsertWateringReminder(plant, wateringTrigger, schedule.getFrequencyDays());

        if (plant.getExpectedTransplantDate() != null) {
            reminderService.createOnce(user, plant, ReminderType.TRANSPLANTE,
                    plant.getExpectedTransplantDate().atTime(schedule.getPreferredTime()).atZone(zone).toInstant());
        }
        if (plant.getExpectedHarvestDate() != null) {
            reminderService.createOnce(user, plant, ReminderType.COLHEITA,
                    plant.getExpectedHarvestDate().atTime(schedule.getPreferredTime()).atZone(zone).toInstant());
        }
    }

    private ZoneId resolveZone(User user) {
        try {
            return ZoneId.of(user.getTimezone());
        } catch (Exception ex) {
            log.warn("Timezone inválido '{}' para usuário {}, usando padrão do sistema",
                    user.getTimezone(), user.getId());
            return ZoneId.systemDefault();
        }
    }

    private Instant lastWateredAt(UUID plantId) {
        return wateringLogRepository.findFirstByPlantInstanceIdOrderByWateredAtDesc(plantId)
                .map(WateringLog::getWateredAt)
                .orElse(null);
    }

    private Instant nextWateringAt(UUID plantId) {
        return reminderRepository
                .findFirstByPlantInstanceIdAndTypeAndStatus(plantId, ReminderType.REGA, ReminderStatus.PENDENTE)
                .map(Reminder::getTriggerAt)
                .orElse(null);
    }
}
