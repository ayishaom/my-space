import { useEffect, useState } from "react";

type Activity = {
  id: number;
  applicationId: number;
  ruleKey: string;
  taskId: number | null;
  taskTitle: string;
  executedAt: string;
};

function describeActivity(ruleKey: string): string {
  switch (ruleKey) {
    case "APPLICATION_SAVED_REVIEW":
      return "Job review task created";
    case "APPLICATION_APPLIED_FOLLOWUP":
      return "Application follow-up created";
    case "APPLICATION_INTERVIEW_PREP":
      return "Interview preparation created";
    default:
      return "Automation completed";
  }
}

export default function ActivityTimeline({
  refreshKey,
}: {
  refreshKey: number;
}) {
  const [activities, setActivities] = useState<Activity[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;

    async function loadActivity() {
      try {
        const response = await fetch('/api/activity');

        if (!response.ok) {
          throw new Error("Failed to load activity");
        }

        const data: Activity[] = await response.json();

        if (!cancelled) {
          setActivities(data);
          setError("");
        }
      } catch {
        if (!cancelled) {
          setError("Could not load automation activity.");
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void loadActivity();

    const interval = window.setInterval(() => {
      void loadActivity();
    }, 60_000);

    return () => {
      cancelled = true;
      window.clearInterval(interval);
    };
  }, [refreshKey]);

  return (
    <section className="activity-timeline">
      <h2>Recent activity</h2>
      <p>See what My Space has done automatically.</p>

      {loading && <p>Loading activity...</p>}
      {error && <p role="alert">{error}</p>}

      {!loading && !error && activities.length === 0 && (
        <p>No automation activity yet.</p>
      )}

      <div className="activity-list">
        {activities.map((activity) => (
          <article key={activity.id} className="activity-item">
            <div>
              <strong>{describeActivity(activity.ruleKey)}</strong>
              <p>{activity.taskTitle}</p>
              <small>
                Application #{activity.applicationId} ·{" "}
                {new Date(activity.executedAt).toLocaleString()}
              </small>
              {activity.taskId === null && (
                <small> · Task deleted (history preserved)</small>
              )}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}