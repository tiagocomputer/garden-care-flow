package com.gardencareflow.api.reminder;

import com.gardencareflow.api.common.NotFoundException;
import com.gardencareflow.api.notification.PushMessage;
import com.gardencareflow.api.notification.PushNotificationSender;
import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.reminder.dto.ReminderResponse;
import com.gardencareflow.api.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final String EVERY_N_DAYS_PREFIX = "EVERY_N_DAYS:";

    private final ReminderRepository reminderRepository;
    private final PushNotificationSender pushSender;

    public ReminderService(ReminderRepository reminderRepository, PushNotificationSender pushSender) {
        this.reminderRepository = reminderRepository;
        this.pushSender = pushSender;
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> list(UUID userId, ReminderStatus status) {
        List<Reminder> reminders = status != null
                ? reminderRepository.findByUserIdAndStatusOrderByTriggerAtAsc(userId, status)
                : reminderRepository.findByUserIdOrderByTriggerAtAsc(userId);
        return reminders.stream().map(ReminderResponse::from).toList();
    }

    @Transactional
    public ReminderResponse complete(UUID userId, UUID reminderId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> new NotFoundException("Lembrete não encontrado"));
        reminder.setStatus(ReminderStatus.CONCLUIDO);
        reminderRepository.save(reminder);

        // Recorrente: agenda a próxima ocorrência.
        Integer everyNDays = parseEveryNDays(reminder.getRecurrenceRule());
        if (reminder.isRecurring() && everyNDays != null) {
            Reminder next = new Reminder();
            next.setUser(reminder.getUser());
            next.setPlantInstance(reminder.getPlantInstance());
            next.setType(reminder.getType());
            next.setTriggerAt(reminder.getTriggerAt().plus(everyNDays, ChronoUnit.DAYS));
            next.setRecurring(true);
            next.setRecurrenceRule(reminder.getRecurrenceRule());
            next.setStatus(ReminderStatus.PENDENTE);
            reminderRepository.save(next);
        }
        return ReminderResponse.from(reminder);
    }

    /** Cria, ou reaproveita o lembrete de rega PENDENTE da planta, ajustando a data de disparo. */
    @Transactional
    public void upsertWateringReminder(PlantInstance plant, Instant triggerAt, int frequencyDays) {
        Reminder reminder = reminderRepository
                .findFirstByPlantInstanceIdAndTypeAndStatus(plant.getId(), ReminderType.REGA, ReminderStatus.PENDENTE)
                .orElseGet(Reminder::new);
        reminder.setUser(plant.getUser());
        reminder.setPlantInstance(plant);
        reminder.setType(ReminderType.REGA);
        reminder.setTriggerAt(triggerAt);
        reminder.setRecurring(true);
        reminder.setRecurrenceRule(EVERY_N_DAYS_PREFIX + frequencyDays);
        reminder.setStatus(ReminderStatus.PENDENTE);
        reminderRepository.save(reminder);
    }

    /** Cria um lembrete único (ex.: transplante, colheita). */
    @Transactional
    public void createOnce(User user, PlantInstance plant, ReminderType type, Instant triggerAt) {
        Reminder reminder = new Reminder();
        reminder.setUser(user);
        reminder.setPlantInstance(plant);
        reminder.setType(type);
        reminder.setTriggerAt(triggerAt);
        reminder.setRecurring(false);
        reminder.setStatus(ReminderStatus.PENDENTE);
        reminderRepository.save(reminder);
    }

    /** Despacha os lembretes vencidos. Chamado pelo job agendado. Retorna quantos foram enviados. */
    @Transactional
    public int dispatchDue(Instant now) {
        List<Reminder> due = reminderRepository
                .findByStatusAndTriggerAtLessThanEqualOrderByTriggerAtAsc(ReminderStatus.PENDENTE, now);
        for (Reminder reminder : due) {
            try {
                pushSender.send(new PushMessage(
                        reminder.getUser().getId(),
                        titleFor(reminder.getType()),
                        bodyFor(reminder.getType()),
                        Map.of("reminderId", reminder.getId().toString(),
                                "type", reminder.getType().name())));
                reminder.setStatus(ReminderStatus.ENVIADO);
                reminderRepository.save(reminder);
            } catch (Exception ex) {
                log.error("Falha ao despachar lembrete {}", reminder.getId(), ex);
            }
        }
        return due.size();
    }

    private static Integer parseEveryNDays(String rule) {
        if (rule == null || !rule.startsWith(EVERY_N_DAYS_PREFIX)) {
            return null;
        }
        try {
            int n = Integer.parseInt(rule.substring(EVERY_N_DAYS_PREFIX.length()).trim());
            return n > 0 ? n : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String titleFor(ReminderType type) {
        return switch (type) {
            case REGA -> "Hora de regar 💧";
            case ADUBACAO -> "Hora de adubar 🌱";
            case TRANSPLANTE -> "Hora de transplantar 🪴";
            case COLHEITA -> "Pronto para colher 🥬";
            case INSPECAO_PRAGAS -> "Inspecione contra pragas 🔍";
        };
    }

    private static String bodyFor(ReminderType type) {
        return switch (type) {
            case REGA -> "Suas plantas estão com sede. Registre a rega no app.";
            case ADUBACAO -> "É um bom momento para adubar suas plantas.";
            case TRANSPLANTE -> "Sua muda está pronta para o transplante.";
            case COLHEITA -> "Sua planta atingiu o tempo previsto de colheita.";
            case INSPECAO_PRAGAS -> "Faça uma checagem rápida em busca de pragas e doenças.";
        };
    }
}
