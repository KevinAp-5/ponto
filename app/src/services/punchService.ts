
import AsyncStorage from '@react-native-async-storage/async-storage';

import { Punch } from '../types/punch.types';
import { getNextPunch } from '../utils/punchUtils';
import { getLocalDateKey } from '../utils/dateUtils';

const STORAGE_KEY = '@glad_service:punches';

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
  photoUri: string,
): Promise<Punch> {
  const punches = await getPunches();

  const today = getLocalDateKey();

  const todayPunches = punches.filter(
    punch =>
      punch.employeeId === employeeId &&
      punch.date === today,
  );

  const nextPunchType = getNextPunch(todayPunches);

  if (!nextPunchType) {
    throw new Error(
      'Todas as marcações de hoje já foram realizadas.',
    );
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
