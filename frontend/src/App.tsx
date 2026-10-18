
import './App.css';

import { useEffect, useState } from 'react';

import type { Job } from './types/job';
import type { Application } from './types/application';

import ApplicationTracker from './components/ApplicationTracker';
import JobMatches from './components/JobMatches';
import Tasks from './components/Tasks';
import ReminderCenter from './components/ReminderCenter';
import ActivityTimeline from './components/ActivityTimeline';

import { authFetch } from './api/auth';

function App() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [applications, setApplications] = useState<Application[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [search, setSearch] = useState('');
  const [saveMessage, setSaveMessage] = useState<string | null>(null);

  const [importing, setImporting] = useState(false);
  const [importMessage, setImportMessage] = useState<string | null>(null);

  const [matchesRefreshKey, setMatchesRefreshKey] = useState(0);
  const [activityRefreshKey, setActivityRefreshKey] = useState(0);

  // Search jobs by title or company
  const filteredJobs = jobs.filter((job) => {
    const query = search.trim().toLowerCase();

    return (
      job.title.toLowerCase().includes(query) ||
      job.company.toLowerCase().includes(query)
    );
  });

  // Check whether a job is already tracked
  function isJobSaved(jobId: number): boolean {
    return applications.some(
      (application) => application.job.id === jobId
    );
  }

  // Save a job
  async function handleSaveJob(jobId: number): Promise<void> {
    setSaveMessage(null);

    try {
      const response = await authFetch('/api/applications', {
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

      setApplications((previous) => [
        ...previous,
        newApplication,
      ]);

      setSaveMessage('Job saved successfully!');

      // Refresh automation activity immediately
      setActivityRefreshKey((previous) => previous + 1);
    } catch (error) {
      setSaveMessage(
        error instanceof Error
          ? error.message
          : 'Something went wrong'
      );
    }
  }

  // Import new jobs from Remotive
  async function handleImportJobs(): Promise<void> {
    setImporting(true);
    setImportMessage(null);

    try {
      const response = await authFetch('/api/jobs/import', {
        method: 'POST',
      });

      if (response.status === 429) {
        setImportMessage(
          'Import limit reached. Please try again later.'
        );
        return;
      }

      if (!response.ok) {
        throw new Error('Failed to import jobs');
      }

      const result: { imported: number } = await response.json();

      // Refresh the dashboard
      const jobsResponse = await fetch('/api/jobs');

      if (!jobsResponse.ok) {
        throw new Error(
          'Jobs imported, but the dashboard could not refresh.'
        );
      }

      const updatedJobs: Job[] = await jobsResponse.json();

      setJobs(updatedJobs);
      setError(null);

      // Refresh the Best Matches section
      setMatchesRefreshKey((previous) => previous + 1);

      setImportMessage(
        `${result.imported} new job${
          result.imported === 1 ? '' : 's'
        } imported successfully!`
      );
    } catch (error) {
      setImportMessage(
        error instanceof Error
          ? error.message
          : 'Something went wrong during import.'
      );
    } finally {
      setImporting(false);
    }
  }

  // Update an existing application
  async function handleUpdateApplication(
    id: number,
    status: Application['status'],
    notes: string
  ): Promise<void> {
    const response = await authFetch(`/api/applications/${id}`, {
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
        application.id === id
          ? updatedApplication
          : application
      )
    );

    // Refresh automation activity after status changes
    setActivityRefreshKey((previous) => previous + 1);
  }

  // Load jobs on startup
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
      .catch((error: unknown) => {
        setError(
          error instanceof Error
            ? error.message
            : 'Failed to load jobs'
        );
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  // Load saved applications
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
        console.error(
          'Failed to fetch applications:',
          error
        );
      });
  }, []);

  return (
    <main>
      <h1>Orbic</h1>

      <h2>Job Dashboard</h2>

      <p>
        Discover, save, and track your job opportunities.
      </p>

      <p>
        Tracked applications: {applications.length}
      </p>

      {/* Available jobs */}
      <section>
        <h3>Available Jobs</h3>

        <div className="import-controls">
          <button
            type="button"
            onClick={() => void handleImportJobs()}
            disabled={importing}
          >
            {importing ? 'Importing...' : 'Import Jobs'}
          </button>

          {importMessage && (
            <p role="status">{importMessage}</p>
          )}
        </div>

        <input
          type="search"
          placeholder="Search by title or company..."
          value={search}
          onChange={(event) =>
            setSearch(event.target.value)
          }
        />

        {saveMessage && (
          <p role="status">{saveMessage}</p>
        )}

        {loading && <p>Loading jobs...</p>}

        {error && <p role="alert">{error}</p>}

        {!loading &&
          !error &&
          filteredJobs.length === 0 && (
            <p>
              {jobs.length === 0
                ? 'No jobs available yet.'
                : 'No jobs match your search.'}
            </p>
          )}

        {!loading &&
          !error &&
          filteredJobs.map((job) => (
            <article key={job.id}>
              <h4>{job.title}</h4>

              <p>
                {job.company} — {job.location}
              </p>

              <p>
                Type: {job.type.replaceAll('_', ' ')}
              </p>

              <p>Source: {job.source}</p>

              <a
                href={job.url}
                target="_blank"
                rel="noopener noreferrer"
              >
                View Original Listing
              </a>

              <div className="job-actions">
                <button
                  type="button"
                  onClick={() => void handleSaveJob(job.id)}
                  disabled={isJobSaved(job.id)}
                >
                  {isJobSaved(job.id)
                    ? 'Saved'
                    : 'Save Job'}
                </button>
              </div>
            </article>
          ))}
      </section>

      {/* Day 6: Job matching */}
      <JobMatches
        onSaveJob={handleSaveJob}
        isJobSaved={isJobSaved}
        refreshKey={matchesRefreshKey}
      />

      {/* Application tracker */}
      <ApplicationTracker
        applications={applications}
        onUpdate={handleUpdateApplication}
      />

      {/* Day 10: Notifications & Activity */}
      <div className="dashboard-activity-grid">
        <ReminderCenter />

        <ActivityTimeline
          refreshKey={activityRefreshKey}
        />
      </div>

      {/* Task management */}
      <Tasks applications={applications} />
    </main>
  );
}

export default App;
