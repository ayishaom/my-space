import './App.css';
import { useEffect, useState } from 'react';
import type { Job } from './types/job';
import type { Application } from './types/application';
import ApplicationTracker from './components/ApplicationTracker';

function App() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [saveMessage, setSaveMessage] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState('');
  const [applications, setApplications] = useState<Application[]>([]);

  const filteredJobs = jobs.filter((job) => {
    const query = search.toLowerCase();

    return (
      job.title.toLowerCase().includes(query) ||
      job.company.toLowerCase().includes(query)
    );
});

async function handleSaveJob(jobId: number) {
  setSaveMessage(null);

  try {
    const response = await fetch('/api/applications', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        jobId,
        status: 'SAVED',
        notes: null,
      }),
    });

    if (response.status === 409) {
      setSaveMessage('This job is already saved.');
      return;
    }

    if (!response.ok) {
      throw new Error('Failed to save job');
    }

    const newApplication: Application = await response.json();

    setApplications((previous) => [...previous, newApplication]);
    setSaveMessage('Job saved successfully!');
  } catch (error) {
    setSaveMessage(
      error instanceof Error ? error.message : 'Something went wrong'
    );
  }
}

function isJobSaved(jobId: number): boolean {
  return applications.some((application) => application.job.id === jobId);
}



async function handleUpdateApplication(
  id: number,
  status: Application['status'],
  notes: string
): Promise<void> {
  const response = await fetch(`/api/applications/${id}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      status,
      notes,
    }),
  });

  if (!response.ok) {
    throw new Error('Failed to update application');
  }

  const updatedApplication: Application = await response.json();

  setApplications((previous) =>
    previous.map((application) =>
      application.id === id ? updatedApplication : application
    )
  );
}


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

  useEffect(() => {
  fetch('/api/applications')
    .then((response) => {
      if (!response.ok) {
        throw new Error('Failed to load applications');
      }

      return response.json();
    })
    .then((data: Application[]) => {
      setApplications(data);
    })
    .catch((error) => {
      console.error('Failed to fetch applications:', error);
    });
}, []);

  return (
    <main>
      <h1>Orbic</h1>
      <h2>Job Dashboard</h2>
      <p>Discover, save, and track your job opportunities.</p>

      <p>Tracked applications: {applications.length}</p>

      <section>
        <h3>Available Jobs</h3>
        <input
          type="search"
          placeholder="Search by title or company..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
        {saveMessage && <p role="status">{saveMessage}</p>}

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
            <button 
               onClick={() => handleSaveJob(job.id)}
               disabled={isJobSaved(job.id)}
               >
                {isJobSaved(job.id) ? 'Saved' : 'Save Job'}
            </button>
          </article>
        ))}
      </section>
      <ApplicationTracker
         applications={applications}
         onUpdate={handleUpdateApplication}
       />
    </main>
  );
}

export default App;