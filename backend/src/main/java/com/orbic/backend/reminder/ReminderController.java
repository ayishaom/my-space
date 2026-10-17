package com.orbic.backend.reminder;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    public List<ReminderResponse> getReminders() {
        return reminderService.getActiveReminders();
    }

    @PatchMapping("/{id}/dismiss")
    public ReminderResponse dismissReminder(@PathVariable Long id) {
        return reminderService.dismissReminder(id);
    }
}