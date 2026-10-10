export type Job = {
  id: number;
  title: string;
  company: string;
  location: string;
  type: string;
  url: string;
  description: string | null;
  source: string;
  discoveredAt: string;
};