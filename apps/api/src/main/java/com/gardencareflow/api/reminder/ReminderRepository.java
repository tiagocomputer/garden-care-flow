package com.gardencareflow.api.reminder;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findByUserIdOrderByTriggerAtAsc(UUID userId);

    List<Reminder> findByUserIdAndStatusOrderByTriggerAtAsc(UUID userId, ReminderStatus status);

    Optional<Reminder> findByIdAndUserId(UUID id, UUID userId);

    Optional<Reminder> findFirstByPlantInstanceIdAndTypeAndStatus(
            UUID plantInstanceId, ReminderType type, ReminderStatus status);

    @EntityGraph(attributePaths = {"user"})
    List<Reminder> findByStatusAndTriggerAtLessThanEqualOrderByTriggerAtAsc(
            ReminderStatus status, Instant threshold);
}
