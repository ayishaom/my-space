import type { Job } from './job';

export type Application = {
  id: number;
  job: Job;
  status: 'SAVED' | 'APPLIED' | 'INTERVIEW' | 'OFFER' | 'REJECTED';
  appliedAt: string | null;
  notes: string | null;
};