export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH';

export type Task = {
  id: number;
  title: string;
  description: string | null;
  dueDate: string | null;
  priority: TaskPriority;
  completed: boolean;
  applicationId: number | null;
  createdAt: string | null;
};

export type CreateTaskRequest = {
  title: string;
  description: string | null;
  dueDate: string | null;
  priority: TaskPriority;
  applicationId: number | null;
};