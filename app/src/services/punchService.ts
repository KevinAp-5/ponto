
import AsyncStorage from '@react-native-async-storage/async-storage';
import { Punch, PunchType } from '../types/punch.types';

const STORAGE_KEY = '@glad_service:punches';

export const PUNCH_ORDER: PunchType[] = [
  'ENTRY',
  'LUNCH_START',
  'LUNCH_END',
  'EXIT',
];

export const punchLabels: Record<PunchType, string> = {
  ENTRY: 'Entrada',
  LUNCH_START: 'Saída para almoço',
  LUNCH_END: 'Retorno do almoço',
  EXIT: 'Saída',
};

export function getLocalDateKey(): string {
  const date = new Date();

  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
}

export async function getPunches(): Promise<Punch[]> {
  const data = await AsyncStorage.getItem(STORAGE_KEY);

  return data ? JSON.parse(data) : [];
}

export async function getEmployeePunches(
  employeeId: string,
  date: string,
): Promise<Punch[]> {
  const punches = await getPunches();

  return punches
    .filter(
      punch =>
        punch.employeeId === employeeId &&
        punch.date === date,
    )
    .sort(
      (a, b) =>
        new Date(a.timestamp).getTime() -
        new Date(b.timestamp).getTime(),
    );
}

export async function registerPunch(
  employeeId: string,
  photoUri: string
): Promise<Punch> {
  const punches = await getPunches();
  const today = getLocalDateKey();

  const todayPunches = punches
    .filter(
      punch =>
        punch.employeeId === employeeId &&
        punch.date === today,
    )
    .sort(
      (a, b) =>
        new Date(a.timestamp).getTime() -
        new Date(b.timestamp).getTime(),
    );

  if (todayPunches.length >= PUNCH_ORDER.length) {
    throw new Error('Todas as marcações de hoje já foram realizadas.');
  }

  const nextPunchType = PUNCH_ORDER[todayPunches.length];

  const sequenceIsValid = todayPunches.every(
    (punch, index) => punch.type === PUNCH_ORDER[index],
  );

  if (!sequenceIsValid) {
    throw new Error('A sequência de marcações está inconsistente.');
  }

  const newPunch: Punch = {
    id: `${employeeId}-${Date.now()}`,
    employeeId,
    type: nextPunchType,
    timestamp: new Date().toISOString(),
    date: today,
    photoUri,
  };

  await AsyncStorage.setItem(
    STORAGE_KEY,
    JSON.stringify([...punches, newPunch]),
  );

  return newPunch;
}
