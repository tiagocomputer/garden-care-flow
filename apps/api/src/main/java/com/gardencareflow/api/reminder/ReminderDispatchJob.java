package com.gardencareflow.api.reminder;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Job que varre lembretes vencidos e dispara as notificações.
 * Em produção, considere migrar para uma fila com atraso (ex.: Redisson DelayedQueue)
 * para reduzir latência e custo de varredura.
 */
@Component
@Profile("!test")
public class ReminderDispatchJob {

    private final ReminderService reminderService;

    public ReminderDispatchJob(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(fixedDelayString = "${app.reminders.dispatch-interval-ms:60000}")
    public void run() {
        reminderService.dispatchDue(Instant.now());
    }
}
