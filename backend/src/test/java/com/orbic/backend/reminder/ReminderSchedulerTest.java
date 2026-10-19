
package com.orbic.backend.reminder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReminderSchedulerTest {

    private ReminderService reminderService;
    private ReminderScheduler reminderScheduler;

    @BeforeEach
    void setUp() {
        reminderService = mock(ReminderService.class);
        reminderScheduler = new ReminderScheduler(reminderService);
    }

    @Test
    void schedulerCallsReminderGenerationOnce() {
        when(reminderService.generateReminders()).thenReturn(2);

        reminderScheduler.checkDeadlines();

        verify(reminderService, times(1)).generateReminders();
    }

    @Test
    void schedulerHandlesZeroNewReminders() {
        when(reminderService.generateReminders()).thenReturn(0);

        assertDoesNotThrow(() -> reminderScheduler.checkDeadlines());

        verify(reminderService, times(1)).generateReminders();
    }

    @Test
    void schedulerPropagatesGenerationFailure() {
        when(reminderService.generateReminders())
                .thenThrow(new IllegalStateException(
                        "Reminder generation failed"
                ));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> reminderScheduler.checkDeadlines()
        );

        assertEquals(
                "Reminder generation failed",
                exception.getMessage()
        );

        verify(reminderService, times(1)).generateReminders();
    }
}
