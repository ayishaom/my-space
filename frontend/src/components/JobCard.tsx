
import type { Job } from '../types/job';

type Props = {
  job: Job;
  onSaveJob: (jobId: number) => Promise<void>;
  isSaved: boolean;
  score?: number;
  reasons?: string[];
};

const SKILLS = [
  'Java',
  'Python',
  'JavaScript',
  'TypeScript',
  'React',
  'Angular',
  'Vue',
  'Spring Boot',
  'SQL',
  'PostgreSQL',
  'Docker',
  'Kubernetes',
  'Git',
  'Linux',
  'HTML',
  'CSS',
  'C++',
  'C#',
  'AWS',
  'Azure',
  'Networking',
  'Cybersecurity',
];

function extractSkills(description: string | null): string[] {
  if (!description) {
    return [];
  }

  return SKILLS.filter((skill) => {
    const escaped = skill.replace(
      /[.*+?^${}()|[\]\\]/g,
      '\\$&'
    );

    const pattern = new RegExp(
      `(^|[^\\p{L}\\p{N}])${escaped}(?=$|[^\\p{L}\\p{N}])`,
      'iu'
    );

    return pattern.test(description);
  });
}

function formatValue(value: string | null | undefined): string {
  if (!value || value === 'UNKNOWN' || value === 'UNSPECIFIED') {
    return 'Not specified';
  }

  return value
    .toLowerCase()
    .replaceAll('_', ' ')
    .replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function formatDeadline(value: string | null): string {
  if (!value) {
    return 'Not provided';
  }

  const date = new Date(`${value}T00:00:00`);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  return date.toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}

function getDescriptionPreview(
  description: string | null
): string {
  if (!description) {
    return 'No description available for this listing.';
  }

  const cleaned = description
    .replace(/<[^>]*>/g, ' ')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&amp;/gi, '&')
    .replace(/\s+/g, ' ')
    .trim();

  if (cleaned.length <= 280) {
    return cleaned;
  }

  return `${cleaned.slice(0, 280).trimEnd()}...`;
}

export default function JobCard({
  job,
  onSaveJob,
  isSaved,
  score,
  reasons,
}: Props) {
  const skills = extractSkills(job.description);

  return (
    <article className="job-card">
      <div className="job-card-header">
        <div>
          <h4>{job.title}</h4>
          <p className="job-company">{job.company}</p>
          <p className="job-location">{job.location}</p>
        </div>

        {score !== undefined && (
          <div className="match-score">
            <strong>{score}/100</strong>
            <span>Match score</span>
          </div>
        )}
      </div>

      <div className="job-tags">
        <span className="job-tag">
          {formatValue(job.type)}
        </span>

        <span className="job-tag">
          {formatValue(job.experienceLevel)}
        </span>

        <span className="job-tag">
          {formatValue(job.workArrangement)}
        </span>
      </div>

      <p className="job-description">
        {getDescriptionPreview(job.description)}
      </p>

      <div className="job-skills">
        <h5>Skills mentioned</h5>

        {skills.length > 0 ? (
          <div className="skill-tags">
            {skills.map((skill) => (
              <span className="skill-tag" key={skill}>
                {skill}
              </span>
            ))}
          </div>
        ) : (
          <p className="job-muted">
            No recognized skills found in the description.
          </p>
        )}
      </div>

      {score !== undefined && (
        <div className="match-details">
          <progress
            value={score}
            max={100}
            aria-label={`Match score for ${job.title}`}
          />

          {reasons && reasons.length > 0 && (
            <p>
              <strong>Why it matches:</strong>{' '}
              {reasons.join(' · ')}
            </p>
          )}
        </div>
      )}

      <div className="job-meta">
        <p>
          <strong>Deadline:</strong>{' '}
          {formatDeadline(job.applicationDeadline)}
        </p>

        <p>
          <strong>Source:</strong> {job.source}
        </p>
      </div>

      <div className="job-card-actions">
        <a
          href={job.url}
          target="_blank"
          rel="noopener noreferrer"
          className="job-link"
        >
          View Original Listing
        </a>

        <button
          type="button"
          onClick={() => void onSaveJob(job.id)}
          disabled={isSaved}
        >
          {isSaved ? 'Saved' : 'Save Job'}
        </button>
      </div>
    </article>
  );
}
