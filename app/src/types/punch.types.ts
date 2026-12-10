
export type PunchType =
  | 'ENTRY'
  | 'LUNCH_START'
  | 'LUNCH_END'
  | 'EXIT';

export interface Punch {
  id: string;
  employeeId: string;
  type: PunchType;
  timestamp: string;
  date: string;
  photoUri?: string;
}
