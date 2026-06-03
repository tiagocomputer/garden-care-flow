package com.gardencareflow.api.reminder;

import com.gardencareflow.api.reminder.dto.ReminderResponse;
import com.gardencareflow.api.security.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/reminders")
@Tag(name = "Lembretes")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    public List<ReminderResponse> list(@RequestParam(required = false) ReminderStatus status) {
        return reminderService.list(SecurityUtils.currentUserId(), status);
    }

    @PostMapping("/{id}/complete")
    public ReminderResponse complete(@PathVariable UUID id) {
        return reminderService.complete(SecurityUtils.currentUserId(), id);
    }
}
