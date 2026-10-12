
import type { Job } from './job';

export type JobMatch = {
  job: Job;
  score: number;
  reasons: string[];
};
