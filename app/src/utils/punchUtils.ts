
import { Punch, PunchType } from '../types/punch.types';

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

export function getNextPunch(
  punches: Punch[],
): PunchType | null {
  const orderedPunches = [...punches].sort(
    (a, b) =>
      new Date(a.timestamp).getTime() -
      new Date(b.timestamp).getTime(),
  );

  const sequenceIsValid = orderedPunches.every(
    (punch, index) => punch.type === PUNCH_ORDER[index],
  );

  if (!sequenceIsValid) {
    throw new Error('Sequência de marcações inválida.');
  }

  return PUNCH_ORDER[orderedPunches.length] ?? null;
}
