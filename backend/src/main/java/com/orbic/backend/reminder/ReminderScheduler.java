package com.orbic.backend.reminder;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {

    private final ReminderService reminderService;

    public ReminderScheduler(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    public void checkDeadlines() {
        int created = reminderService.generateReminders();

        if (created > 0) {
            System.out.println(
                    "[Orbic Scheduler] Generated "
                    + created + " new reminder(s)."
            );
        }
    }
}