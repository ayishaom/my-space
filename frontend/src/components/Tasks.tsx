
import { useEffect, useState } from 'react';

import type { Application } from '../types/application';
import type {
  Task,
  TaskPriority,
  CreateTaskRequest,
} from '../types/task';

import { authFetch } from '../api/auth';

type TasksProps = {
  applications: Application[];
};

function Tasks({ applications }: TasksProps) {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const [busyTaskId, setBusyTaskId] = useState<number | null>(null);

  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [dueDate, setDueDate] = useState('');
  const [priority, setPriority] = useState<TaskPriority>('MEDIUM');
  const [applicationId, setApplicationId] = useState('');

  useEffect(() => {
    let cancelled = false;

    async function loadTasks() {
      try {
        const response = await fetch('/api/tasks');

        if (!response.ok) {
          throw new Error('Failed to load tasks');
        }

        const data: Task[] = await response.json();

        if (!cancelled) {
          setTasks(data);
          setError(null);
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err instanceof Error ? err.message : 'Failed to load tasks'
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void loadTasks();

    return () => {
      cancelled = true;
    };
  }, []);

  async function handleCreateTask(
    event: React.FormEvent<HTMLFormElement>
  ) {
    event.preventDefault();

    if (!title.trim()) {
      setError('Task title is required.');
      return;
    }

    setSaving(true);
    setError(null);
    setMessage(null);

    const request: CreateTaskRequest = {
      title: title.trim(),
      description: description.trim() || null,
      dueDate: dueDate || null,
      priority,
      applicationId: applicationId ? Number(applicationId) : null,
    };

    try {
      const response = await authFetch('/api/tasks', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
      });

      if (!response.ok) {
        throw new Error('Failed to create task');
      }

      const createdTask: Task = await response.json();

      setTasks((previous) => [...previous, createdTask]);

      setTitle('');
      setDescription('');
      setDueDate('');
      setPriority('MEDIUM');
      setApplicationId('');

      setMessage('Task created successfully!');
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to create task'
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleToggleCompleted(task: Task) {
    setBusyTaskId(task.id);
    setError(null);
    setMessage(null);

    try {
      const response = await authFetch(`/api/tasks/${task.id}`, {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          completed: !task.completed,
        }),
      });

      if (!response.ok) {
        throw new Error('Failed to update task');
      }

      const updatedTask: Task = await response.json();

      setTasks((previous) =>
        previous.map((current) =>
          current.id === updatedTask.id ? updatedTask : current
        )
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to update task'
      );
    } finally {
      setBusyTaskId(null);
    }
  }

  async function handleDeleteTask(taskId: number) {
    const confirmed = window.confirm(
      'Are you sure you want to delete this task?'
    );

    if (!confirmed) {
      return;
    }

    setBusyTaskId(taskId);
    setError(null);
    setMessage(null);

    try {
      const response = await authFetch(`/api/tasks/${taskId}`, {
        method: 'DELETE',
      });

      if (!response.ok) {
        throw new Error('Failed to delete task');
      }

      setTasks((previous) =>
        previous.filter((task) => task.id !== taskId)
      );

      setMessage('Task deleted.');
    } catch (err) {
      setError(
        err instanceof Error ? err.message : 'Failed to delete task'
      );
    } finally {
      setBusyTaskId(null);
    }
  }

  // Use local calendar dates rather than UTC conversions.
  function getToday(): string {
    const now = new Date();

    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  const today = getToday();

  const sortedTasks = [...tasks].sort((a, b) => {
    if (a.completed !== b.completed) {
      return a.completed ? 1 : -1;
    }

    if (a.dueDate === null) return 1;
    if (b.dueDate === null) return -1;

    return a.dueDate.localeCompare(b.dueDate);
  });

  const pendingCount = tasks.filter((task) => !task.completed).length;
  const completedCount = tasks.filter((task) => task.completed).length;

  const overdueCount = tasks.filter(
    (task) =>
      !task.completed &&
      task.dueDate !== null &&
      task.dueDate < today
  ).length;

  function getApplicationLabel(id: number | null): string | null {
    if (id === null) return null;

    const application = applications.find((item) => item.id === id);

    return application
      ? `${application.job.title} — ${application.job.company}`
      : `Application #${id}`;
  }

  return (
    <section className="tasks-section">
      <h2>My Tasks</h2>

      <p>
        Manage your deadlines, job applications, and personal goals.
      </p>

      <div className="task-stats">
        <span>Pending: {pendingCount}</span>
        <span>Completed: {completedCount}</span>
        <span>Overdue: {overdueCount}</span>
      </div>

      <h3>Create Task</h3>

      <form
        className="task-form"
        onSubmit={(event) => void handleCreateTask(event)}
      >
        <label>
          Task title
          <input
            type="text"
            value={title}
            maxLength={255}
            required
            placeholder="e.g. Tailor CV for Ericsson"
            onChange={(event) => setTitle(event.target.value)}
          />
        </label>

        <label>
          Description (optional)
          <textarea
            value={description}
            placeholder="Add some details..."
            onChange={(event) => setDescription(event.target.value)}
          />
        </label>

        <div className="task-form-row">
          <label>
            Deadline (optional)
            <input
              type="date"
              value={dueDate}
              onChange={(event) => setDueDate(event.target.value)}
            />
          </label>

          <label>
            Priority
            <select
              value={priority}
              onChange={(event) =>
                setPriority(event.target.value as TaskPriority)
              }
            >
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
            </select>
          </label>
        </div>

        <label>
          Linked application (optional)
          <select
            value={applicationId}
            onChange={(event) => setApplicationId(event.target.value)}
          >
            <option value="">No linked application</option>

            {applications.map((application) => (
              <option key={application.id} value={application.id}>
                {application.job.title} — {application.job.company}
              </option>
            ))}
          </select>
        </label>

        <button type="submit" disabled={saving}>
          {saving ? 'Creating...' : 'Create Task'}
        </button>
      </form>

      {error && <p role="alert">{error}</p>}
      {message && <p role="status">{message}</p>}

      <h3>Task List</h3>

      {loading && <p>Loading tasks...</p>}

      {!loading && sortedTasks.length === 0 && (
        <p>No tasks yet. Create your first task above.</p>
      )}

      <div className="task-list">
        {sortedTasks.map((task) => {
          const overdue =
            !task.completed &&
            task.dueDate !== null &&
            task.dueDate < today;

          const applicationLabel = getApplicationLabel(
            task.applicationId
          );

          return (
            <article
              key={task.id}
              className={`task-card ${task.completed ? 'task-completed' : ''} ${
                overdue ? 'task-overdue' : ''
              }`}
            >
              <div className="task-card-header">
                <label className="task-checkbox-label">
                  <input
                    type="checkbox"
                    checked={task.completed}
                    disabled={busyTaskId === task.id}
                    onChange={() => void handleToggleCompleted(task)}
                  />
                  <strong>{task.title}</strong>
                </label>

                <span
                  className={`task-priority priority-${task.priority.toLowerCase()}`}
                >
                  {task.priority} priority
                </span>
              </div>

              {task.description && <p>{task.description}</p>}

              {task.dueDate && (
                <p>
                  Deadline: {task.dueDate}
                  {overdue && <strong> — Overdue!</strong>}
                </p>
              )}

              {applicationLabel && (
                <p>Application: {applicationLabel}</p>
              )}

              <button
                type="button"
                disabled={busyTaskId === task.id}
                onClick={() => void handleDeleteTask(task.id)}
              >
                Delete Task
              </button>
            </article>
          );
        })}
      </div>
    </section>
  );
}

export default Tasks;
