
import { useEffect, useState } from 'react';

import type { Reminder, ReminderType } from '../types/reminder';

import { authFetch } from '../api/auth';

const POLL_INTERVAL_MS = 60_000;

const REMINDER_LABELS: Record<ReminderType, string> = {
  UPCOMING: 'Upcoming',
  DUE_TODAY: 'Due today',
  OVERDUE: 'Overdue',
};

const REMINDER_ORDER: Record<ReminderType, number> = {
  OVERDUE: 0,
  DUE_TODAY: 1,
  UPCOMING: 2,
};

function ReminderCenter() {
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function loadReminders() {
      try {
        const response = await fetch('/api/reminders');

        if (!response.ok) {
          throw new Error('Failed to load reminders');
        }

        const data: Reminder[] = await response.json();

        if (!cancelled) {
          setReminders(data);
          setError(null);
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err instanceof Error
              ? err.message
              : 'Failed to load reminders'
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void loadReminders();

    const intervalId = window.setInterval(() => {
      void loadReminders();
    }, POLL_INTERVAL_MS);

    return () => {
      cancelled = true;
      window.clearInterval(intervalId);
    };
  }, []);

  async function handleDismiss(id: number) {
    setBusyId(id);
    setError(null);

    try {
      const response = await authFetch(`/api/reminders/${id}/dismiss`, {
        method: 'PATCH',
      });

      if (!response.ok) {
        throw new Error('Failed to dismiss reminder');
      }

      setReminders((previous) =>
        previous.filter((reminder) => reminder.id !== id)
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to dismiss reminder'
      );
    } finally {
      setBusyId(null);
    }
  }

  const sortedReminders = [...reminders].sort((a, b) => {
    const priorityDifference =
      REMINDER_ORDER[a.reminderType] -
      REMINDER_ORDER[b.reminderType];

    if (priorityDifference !== 0) {
      return priorityDifference;
    }

    return (a.dueDate ?? '').localeCompare(b.dueDate ?? '');
  });

  return (
    <section className="reminders-section">
      <div className="reminders-heading">
        <h2>
          <span aria-hidden="true">🔔 </span>
          Notifications
        </h2>

        <span
          className="reminder-count"
          aria-label={`${reminders.length} active notifications`}
        >
          {reminders.length} active
        </span>
      </div>

      <p>
        Tasks that need your attention, including upcoming and overdue deadlines.
      </p>

      {error && <p role="alert">{error}</p>}

      {loading && <p>Loading reminders...</p>}

      {!loading && reminders.length === 0 && (
        <p>You're all caught up. No active reminders.</p>
      )}

      <div className="reminder-list">
        {sortedReminders.map((reminder) => (
          <article
            key={reminder.id}
            className={`reminder-card reminder-${reminder.reminderType.toLowerCase()}`}
          >
            <div className="reminder-card-header">
              <strong>
                {REMINDER_LABELS[reminder.reminderType]}
              </strong>

              {reminder.dueDate && (
                <span>Due {reminder.dueDate}</span>
              )}
            </div>

            <h3>{reminder.taskTitle}</h3>

            <p>{reminder.message}</p>

            <button
              type="button"
              disabled={busyId === reminder.id}
              onClick={() => void handleDismiss(reminder.id)}
            >
              {busyId === reminder.id
                ? 'Dismissing...'
                : 'Dismiss'}
            </button>
          </article>
        ))}
      </div>
    </section>
  );
}

export default ReminderCenter;
