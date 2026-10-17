export type ReminderType = 'UPCOMING' | 'DUE_TODAY' | 'OVERDUE';

export type Reminder = {
  id: number;
  taskId: number;
  taskTitle: string;
  dueDate: string | null;
  reminderType: ReminderType;
  message: string;
  dismissed: boolean;
  createdAt: string | null;
};