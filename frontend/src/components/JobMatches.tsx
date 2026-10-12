
import { useEffect, useState } from 'react';
import type { JobMatch } from '../types/jobMatch';

type Props = {
  onSaveJob: (jobId: number) => Promise<void>;
  isJobSaved: (jobId: number) => boolean;
  refreshKey: number;
};

export default function JobMatches({
  onSaveJob,
  isJobSaved,
  refreshKey,
}: Props) {
  const [matches, setMatches] = useState<JobMatch[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function loadMatches() {
      setLoading(true);
      setError(null);

      try {
        const response = await fetch('/api/jobs/matches');

        if (!response.ok) {
          throw new Error('Failed to load job matches');
        }

        const data: JobMatch[] = await response.json();

        if (!cancelled) {
          setMatches(data);
        }
      } catch (error) {
        if (!cancelled) {
          setError(
            error instanceof Error
              ? error.message
              : 'Something went wrong'
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void loadMatches();

    return () => {
      cancelled = true;
    };
  }, [refreshKey]);

  return (
    <section className="matches-section">
      <h3>Best Matches</h3>

      <p>
        Jobs ranked by your skills, experience level,
        and preferred locations.
      </p>

      {loading && <p>Calculating matches...</p>}

      {error && <p role="alert">{error}</p>}

      {!loading && !error && matches.length === 0 && (
        <p>No jobs available to match yet.</p>
      )}

      {!loading &&
        !error &&
        matches.map((match) => (
          <article key={match.job.id}>
            <h4>{match.job.title}</h4>

            <p>
              {match.job.company} — {match.job.location}
            </p>

            <p>
              <strong>
                Match Score: {match.score}/100
              </strong>
            </p>

            <progress
              value={match.score}
              max={100}
              aria-label={`Match score for ${match.job.title}`}
            />

            <p>
              <strong>Why it matches:</strong>{' '}
              {match.reasons.length > 0
                ? match.reasons.join(' · ')
                : 'No matching criteria found'}
            </p>

            <a
              href={match.job.url}
              target="_blank"
              rel="noopener noreferrer"
            >
              View Original Listing
            </a>

            <div className="job-actions">
              <button
                type="button"
                onClick={() => void onSaveJob(match.job.id)}
                disabled={isJobSaved(match.job.id)}
              >
                {isJobSaved(match.job.id)
                  ? 'Saved'
                  : 'Save Job'}
              </button>
            </div>
          </article>
        ))}
    </section>
  );
}
