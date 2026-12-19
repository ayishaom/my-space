
import { useState } from 'react';
import type { Application } from '../types/application';

type ApplicationStatus = Application['status'];

type Props = {
  applications: Application[];
  loadingError?: string | null;
  onUpdate: (
    id: number,
    status: ApplicationStatus,
    notes: string
  ) => Promise<void>;
};

function ApplicationCard({
  application,
  onUpdate,
}: {
  application: Application;
  onUpdate: Props['onUpdate'];
}) {
  const [status, setStatus] = useState<ApplicationStatus>(
    application.status
  );
  const [notes, setNotes] = useState(application.notes ?? '');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  async function handleSubmit() {
    setSaving(true);
    setError(null);
    setSuccess(false);

    try {
      await onUpdate(application.id, status, notes);
      setSuccess(true);
    } catch (error) {
      setError(
        error instanceof Error ? error.message : 'Failed to update application'
      );
    } finally {
      setSaving(false);
    }
  }

  const hasChanges =
    status !== application.status ||
    notes !== (application.notes ?? '');

  return (
    <article>
      <h4>{application.job.title}</h4>
      <p>
        {application.job.company} — {application.job.location}
      </p>

      <label htmlFor={`status-${application.id}`}>Status</label>
      <select
        id={`status-${application.id}`}
        value={status}
        onChange={(event) => {
          setStatus(event.target.value as ApplicationStatus);
          setSuccess(false);
        }}
      >
        <option value="SAVED">Saved</option>
        <option value="APPLIED">Applied</option>
        <option value="INTERVIEW">Interview</option>
        <option value="OFFER">Offer</option>
        <option value="REJECTED">Rejected</option>
      </select>

      <label htmlFor={`notes-${application.id}`}>Notes</label>
      <textarea
        id={`notes-${application.id}`}
        value={notes}
        onChange={(event) => {
          setNotes(event.target.value);
          setSuccess(false);
        }}
        rows={3}
      />

      {application.appliedAt && (
        <p>
          Applied on:{' '}
          {new Date(application.appliedAt).toLocaleDateString()}
        </p>
      )}

      <button
        onClick={handleSubmit}
        disabled={saving || !hasChanges}
      >
        {saving ? 'Saving...' : 'Save Changes'}
      </button>

      {error && <p role="alert">{error}</p>}
      {success && <p role="status">Changes saved successfully.</p>}
    </article>
  );
}

export default function ApplicationTracker({
  loadingError,
  applications,
  onUpdate,
}: Props) {
  return (
    <section>
      <h3>Application Tracker</h3>

      {loadingError ? (
        <p>Your applications are temporarily unavailable.</p>
      ) : applications.length === 0 ? (
        <p>No applications tracked yet.</p>
      ) : (
        applications.map((application) => (
          <ApplicationCard
            key={application.id}
            application={application}
            onUpdate={onUpdate}
          />
        ))
      )}
    </section>
  );
}
