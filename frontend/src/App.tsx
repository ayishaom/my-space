import './App.css';

import { useEffect, useState } from 'react';

import type { Job } from './types/job';
import type { Application } from './types/application';
import type { OrbicPage } from './components/Sidebar';

import Sidebar from './components/Sidebar';
import ApplicationTracker from './components/ApplicationTracker';
import JobMatches from './components/JobMatches';
import Tasks from './components/Tasks';
import ReminderCenter from './components/ReminderCenter';
import ActivityTimeline from './components/ActivityTimeline';

import { authFetch } from './api/auth';

const pageTitles: Record<OrbicPage, string> = {
  overview: 'Your Overview',
  jobs: 'Explore Jobs',
  matches: 'Best Matches',
  applications: 'My Applications',
  tasks: 'My Tasks',
  reminders: 'Reminders',
};

const pageDescriptions: Record<OrbicPage, string> = {
  overview: 'A little progress every day adds up to something beautiful.',
  jobs: 'Discover new opportunities for your next chapter.',
  matches: 'Find opportunities that fit your skills.',
  applications: 'Keep every opportunity beautifully organized.',
  tasks: 'Small steps make meaningful progress.',
  reminders: 'Stay on top of the moments that matter.',
};

type AppProps = {
  userEmail: string;
  onLogout: () => void;
  loggingOut: boolean;
};

function App({
  userEmail,
  onLogout,
  loggingOut,
}: AppProps) {
  const [activePage, setActivePage] = useState<OrbicPage>('overview');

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

  const filteredJobs = jobs.filter((job) => {
    const query = search.trim().toLowerCase();

    return (
      job.title.toLowerCase().includes(query) ||
      job.company.toLowerCase().includes(query)
    );
  });

  function isJobSaved(jobId: number): boolean {
    return applications.some(
      (application) => application.job.id === jobId
    );
  }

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
      setActivityRefreshKey((previous) => previous + 1);
    } catch (error) {
      setSaveMessage(
        error instanceof Error
          ? error.message
          : 'Something went wrong'
      );
    }
  }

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

      const jobsResponse = await fetch('/api/jobs');

      if (!jobsResponse.ok) {
        throw new Error(
          'Jobs imported, but the dashboard could not refresh.'
        );
      }

      const updatedJobs: Job[] = await jobsResponse.json();

      setJobs(updatedJobs);
      setError(null);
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

    setActivityRefreshKey((previous) => previous + 1);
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

  const savedCount = applications.filter(
    (application) => application.status === 'SAVED'
  ).length;

  const appliedCount = applications.filter(
    (application) => application.status !== 'SAVED'
  ).length;

  function renderJobs() {
    return (
      <section className="orbic-content-panel">
        <div className="orbic-panel-heading">
          <h2>Available Opportunities</h2>
          <p>Find something that feels like your next step.</p>
        </div>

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
          aria-label="Search jobs"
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

        {!loading && !error && (
          <div className="orbic-opportunities-grid">
            {filteredJobs.map((job) => (
              <article key={job.id} className="orbic-opportunity-card">
                <h3>{job.title}</h3>
                <p className="orbic-opportunity-company">
                  {job.company} — {job.location}
                </p>
                <p>Type: {job.type.replaceAll('_', ' ')}</p>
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
                    {isJobSaved(job.id) ? 'Saved' : 'Save Job'}
                  </button>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    );
  }

  function renderPage() {
    switch (activePage) {
      case 'overview':
        return (
          <>
            <div className="orbic-stats-grid">
              <div className="orbic-stat-card orbic-stat-pink">
                <span>Tracked Opportunities</span>
                <strong>{applications.length}</strong>
                <small>Your growing career journey</small>
              </div>

              <div className="orbic-stat-card orbic-stat-yellow">
                <span>Saved Jobs</span>
                <strong>{savedCount}</strong>
                <small>Opportunities to explore</small>
              </div>

              <div className="orbic-stat-card orbic-stat-peach">
                <span>Applications in Progress</span>
                <strong>{appliedCount}</strong>
                <small>Steps you've already taken</small>
              </div>
            </div>

            <div className="orbic-overview-grid">
              <section className="orbic-welcome-card">
                <span className="orbic-eyebrow">YOUR LITTLE REMINDER</span>
                <h2>You're growing at your own pace.</h2>
                <p>
                  Every saved opportunity, completed task, and application
                  is part of your journey. Keep going, one step at a time.
                </p>
                <button
                  type="button"
                  onClick={() => setActivePage('jobs')}
                >
                  Explore Opportunities
                </button>
              </section>

              <section className="orbic-growth-preview">
                <span className="orbic-eyebrow">YOUR GROWTH GARDEN</span>
                <span className="orbic-growth-symbol" aria-hidden="true">
                  ✿
                </span>
                <h2>Something lovely is growing.</h2>
                <p>
                  Your personal progress garden is coming soon.
                </p>
              </section>
            </div>

            <ActivityTimeline refreshKey={activityRefreshKey} />
          </>
        );

      case 'jobs':
        return renderJobs();

      case 'matches':
        return (
          <JobMatches
            onSaveJob={handleSaveJob}
            isJobSaved={isJobSaved}
            refreshKey={matchesRefreshKey}
          />
        );

      case 'applications':
        return (
          <ApplicationTracker
            applications={applications}
            onUpdate={handleUpdateApplication}
          />
        );

      case 'tasks':
        return <Tasks applications={applications} />;

      case 'reminders':
        return <ReminderCenter />;
    }
  }

  return (
    <div className="orbic-app-shell">
      <Sidebar
        activePage={activePage}
        onNavigate={setActivePage}
      />

      <main className="orbic-main-content">
        <header className="orbic-page-header">
          <div className="orbic-page-heading">
            <span className="orbic-eyebrow">WELCOME TO ORBIC</span>
            <h1>{pageTitles[activePage]}</h1>
            <p>{pageDescriptions[activePage]}</p>
          </div>

          <div className="orbic-account">
            <div className="orbic-account-avatar" aria-hidden="true">
              ✿
            </div>

            <div className="orbic-account-details">
              <span className="orbic-account-label">MY ACCOUNT</span>
              <span className="orbic-account-email" title={userEmail}>
                {userEmail}
              </span>
            </div>

            <button
              type="button"
              className="orbic-logout-button"
              onClick={onLogout}
              disabled={loggingOut}
            >
              {loggingOut ? 'Signing out...' : 'Sign out'}
            </button>
          </div>
        </header>

        {renderPage()}
      </main>
    </div>
  );
}

export default App;
