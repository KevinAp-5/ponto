
import { useEffect, useState } from 'react';
import {
  View,
  Text,
  Pressable,
  ActivityIndicator,
  Alert,
} from 'react-native';

import { NativeStackScreenProps } from '@react-navigation/native-stack';

import { RootStackParamList } from '../../types/navigation.types';
import { employeesMock } from '../../data/employees.mock';
import { colors } from '../../theme/colors';

import {
  getEmployeePunches,
} from '../../services/punchService';

import {
  PUNCH_ORDER,
  punchLabels,
} from '../../utils/punchUtils';

import { getLocalDateKey } from '../../utils/dateUtils';

import { Punch } from '../../types/punch.types';
import { styles } from './styles';

type Props = NativeStackScreenProps<
  RootStackParamList,
  'PunchConfirmation'
>;

export default function PunchConfirmation({
  navigation,
  route,
}: Props) {
  const { employeeId } = route.params;

  const employee = employeesMock.find(
    item => item.id === employeeId,
  );

  const [punches, setPunches] = useState<Punch[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadPunches() {
      try {
        const data = await getEmployeePunches(
          employeeId,
          getLocalDateKey(),
        );

        setPunches(data);
      } catch {
        Alert.alert(
          'Erro',
          'Não foi possível carregar as marcações.',
        );
      } finally {
        setLoading(false);
      }
    }

    loadPunches();
  }, [employeeId]);

  if (!employee) {
    return (
      <View style={styles.container}>
        <Text>Colaborador não encontrado.</Text>
      </View>
    );
  }

  if (loading) {
    return (
      <View style={styles.container}>
        <ActivityIndicator
          size="large"
          color={colors.primary}
        />
        <Text>Carregando marcações...</Text>
      </View>
    );
  }

  const nextPunch = PUNCH_ORDER[punches.length];

  return (
    <View style={styles.container}>
      <Text style={styles.title}>
        Olá, {employee.name}!
      </Text>

      <Text style={styles.description}>
        Confira sua próxima marcação.
      </Text>

      <View style={styles.card}>
        <Text style={styles.label}>COLABORADOR</Text>
        <Text style={styles.name}>{employee.name}</Text>

        <Text style={styles.label}>PRÓXIMA MARCAÇÃO</Text>

        <Text style={styles.nextStep}>
          {nextPunch
            ? punchLabels[nextPunch]
            : 'Todas as marcações concluídas'}
        </Text>

        <Text style={{ color: colors.textSecondary }}>
          {punches.length} de 4 marcações realizadas hoje
        </Text>
      </View>

      <Pressable
        disabled={!nextPunch}
        onPress={() => {
          navigation.navigate('CameraCapture', {
            employeeId,
          });
        }}
        style={{
          backgroundColor: nextPunch
            ? colors.primary
            : colors.textLight,
          padding: 16,
          borderRadius: 10,
          alignItems: 'center',
          marginTop: 24,
        }}
      >
        <Text
          style={{
            color: '#FFFFFF',
            fontWeight: '600',
            fontSize: 16,
          }}
        >
          {nextPunch
            ? 'Continuar para a foto'
            : 'Marcações concluídas'}
        </Text>
      </Pressable>
    </View>
  );
}
