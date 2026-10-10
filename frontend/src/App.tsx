import { useEffect, useState } from 'react';
import type { Job } from './types/job';

function App() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState('');

  const filteredJobs = jobs.filter((job) => {
    const query = search.toLowerCase();

    return (
      job.title.toLowerCase().includes(query) ||
      job.company.toLowerCase().includes(query)
    );
});

  useEffect(() => {
    fetch('/api/jobs')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Failed to load jobs');
        }

        return response.json();
      })
      .then((data: Job[]) => {
        setJobs(data);
      })
      .catch((error) => {
        setError(error.message);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  return (
    <main>
      <h1>Orbic</h1>
      <h2>Job Dashboard</h2>
      <p>Discover, save, and track your job opportunities.</p>

      <section>
        <h3>Available Jobs</h3>
        <input
          type="search"
          placeholder="Search by title or company..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />

        {loading && <p>Loading jobs...</p>}

        {error && <p role="alert">{error}</p>}
        {!loading && !error && filteredJobs.length === 0 && (
          <p>
            {jobs.length === 0
            ? 'No jobs available yet.'
            : 'No jobs match your search.'}
          </p>
        )}

        {!loading && !error && filteredJobs.map((job) => (
          <article key={job.id}>
            <h4>{job.title}</h4>
            <p>{job.company} — {job.location}</p>
            <p>{job.type}</p>
          </article>
        ))}
      </section>
    </main>
  );
}

export default App;