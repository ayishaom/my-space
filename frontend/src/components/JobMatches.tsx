
import { useEffect, useState } from 'react';

import type { JobMatch } from '../types/jobMatch';
import JobCard from './JobCard';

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
      <div className="section-heading">
        <div>
          <h3>Best Matches</h3>

          <p>
            Jobs ranked by your skills, experience level,
            and preferred locations.
          </p>
        </div>
      </div>

      {loading && <p>Calculating matches...</p>}

      {error && <p role="alert">{error}</p>}

      {!loading && !error && matches.length === 0 && (
        <p>No jobs available to match yet.</p>
      )}

      {!loading && !error && (
        <div className="job-grid">
          {matches.map((match) => (
            <JobCard
              key={match.job.id}
              job={match.job}
              onSaveJob={onSaveJob}
              isSaved={isJobSaved(match.job.id)}
              score={match.score}
              reasons={match.reasons}
            />
          ))}
        </div>
      )}
    </section>
  );
}