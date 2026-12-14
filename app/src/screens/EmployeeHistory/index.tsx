
import { useCallback, useState } from 'react';
import {
  View,
  Text,
  FlatList,
  Image,
  Pressable,
  Modal,
  ActivityIndicator,
  Alert,
} from 'react-native';

import { useFocusEffect } from '@react-navigation/native';
import { NativeStackScreenProps } from '@react-navigation/native-stack';

import { RootStackParamList } from '../../types/navigation.types';
import { employeesMock } from '../../data/employees.mock';
import { Punch, PunchType } from '../../types/punch.types';

import {
  getPunches,
} from '../../services/punchService';

import {
  PUNCH_ORDER,
  punchLabels,
} from '../../utils/punchUtils';

import {
  formatDate,
  formatTime,
} from '../../utils/dateUtils';
import { colors } from '../../theme/colors';

type Props = NativeStackScreenProps<
  RootStackParamList,
  'EmployeeHistory'
>;

interface HistoryDay {
  date: string;
  punches: Punch[];
}

export default function EmployeeHistory({
  navigation,
  route,
}: Props) {
  const { employeeId } = route.params;

  const employee = employeesMock.find(
    item => item.id === employeeId,
  );

  const [history, setHistory] = useState<HistoryDay[]>([]);
  const [loading, setLoading] = useState(true);
  const [selectedPhoto, setSelectedPhoto] = useState<string | null>(null);

  useFocusEffect(
    useCallback(() => {
      async function loadHistory() {
        try {
          setLoading(true);

          const allPunches = await getPunches();

          const employeePunches = allPunches.filter(
            punch => punch.employeeId === employeeId,
          );

          const grouped: Record<string, Punch[]> = {};

          employeePunches.forEach(punch => {
            if (!grouped[punch.date]) {
              grouped[punch.date] = [];
            }

            grouped[punch.date].push(punch);
          });

          const days = Object.entries(grouped)
            .map(([date, punches]) => ({
              date,
              punches: punches.sort(
                (a, b) =>
                  new Date(a.timestamp).getTime() -
                  new Date(b.timestamp).getTime(),
              ),
            }))
            .sort((a, b) => b.date.localeCompare(a.date));

          setHistory(days);
        } catch {
          Alert.alert(
            'Erro',
            'Não foi possível carregar o histórico.',
          );
        } finally {
          setLoading(false);
        }
      }

      loadHistory();
    }, [employeeId]),
  );

  function formatDate(date: string) {
    const [year, month, day] = date.split('-');

    return new Date(
      Number(year),
      Number(month) - 1,
      Number(day),
    ).toLocaleDateString('pt-BR');
  }

  function formatTime(timestamp: string) {
    return new Date(timestamp).toLocaleTimeString('pt-BR', {
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  function renderPunch(
    type: PunchType,
    punches: Punch[],
  ) {
    const punch = punches.find(item => item.type === type);

    return (
      <View
        key={type}
        style={{
          flexDirection: 'row',
          alignItems: 'center',
          justifyContent: 'space-between',
          paddingVertical: 12,
          borderBottomWidth: 1,
          borderBottomColor: colors.border,
        }}
      >
        <View style={{ flex: 1 }}>
          <Text style={{ color: colors.text, fontWeight: '600' }}>
            {punchLabels[type]}
          </Text>

          <Text style={{ color: colors.textSecondary, marginTop: 4 }}>
            {punch
              ? formatTime(punch.timestamp)
              : 'Pendente'}
          </Text>
        </View>

        {punch?.photoUri ? (
          <Pressable
            onPress={() => setSelectedPhoto(punch.photoUri!)}
          >
            <Image
              source={{ uri: punch.photoUri }}
              style={{
                width: 52,
                height: 52,
                borderRadius: 8,
              }}
            />
            <Text style={{ fontSize: 11, color: colors.primary }}>
              Ver foto
            </Text>
          </Pressable>
        ) : (
          <Text
            style={{
              color: punch ? colors.success : colors.textLight,
              fontSize: 13,
            }}
          >
            {punch ? 'Registrado' : 'Não realizado'}
          </Text>
        )}
      </View>
    );
  }

  if (!employee) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
        <Text>Colaborador não encontrado.</Text>
      </View>
    );
  }

  return (
    <View style={{ flex: 1, backgroundColor: colors.background, padding: 20 }}>
      <Pressable
        onPress={() => navigation.goBack()}
        style={{ marginBottom: 20 }}
      >
        <Text style={{ color: colors.primary }}>
          Voltar
        </Text>
      </Pressable>

      <Text style={{ fontSize: 24, fontWeight: '700', color: colors.primary }}>
        Histórico de ponto
      </Text>

      <Text style={{ color: colors.textSecondary, marginTop: 6 }}>
        {employee.name} · {employee.position}
      </Text>

      {loading ? (
        <ActivityIndicator
          size="large"
          color={colors.primary}
          style={{ marginTop: 40 }}
        />
      ) : (
        <FlatList
          data={history}
          keyExtractor={item => item.date}
          showsVerticalScrollIndicator={false}
          contentContainerStyle={{ paddingVertical: 20 }}
          ListEmptyComponent={
            <Text style={{ color: colors.textSecondary, marginTop: 30 }}>
              Nenhuma marcação encontrada para este colaborador.
            </Text>
          }
          renderItem={({ item }) => (
            <View
              style={{
                backgroundColor: colors.surface,
                borderRadius: 12,
                padding: 16,
                marginBottom: 16,
                borderWidth: 1,
                borderColor: colors.border,
              }}
            >
              <Text
                style={{
                  fontSize: 17,
                  fontWeight: '700',
                  color: colors.primary,
                  marginBottom: 8,
                }}
              >
                {formatDate(item.date)}
              </Text>

              {PUNCH_ORDER.map(type =>
                renderPunch(type, item.punches),
              )}
            </View>
          )}
        />
      )}

      <Modal
        visible={selectedPhoto !== null}
        transparent
        animationType="fade"
        onRequestClose={() => setSelectedPhoto(null)}
      >
        <View
          style={{
            flex: 1,
            backgroundColor: 'rgba(0,0,0,0.9)',
            justifyContent: 'center',
            alignItems: 'center',
            padding: 20,
          }}
        >
          {selectedPhoto && (
            <Image
              source={{ uri: selectedPhoto }}
              style={{
                width: '100%',
                height: '75%',
              }}
              resizeMode="contain"
            />
          )}

          <Pressable
            onPress={() => setSelectedPhoto(null)}
            style={{ padding: 20 }}
          >
            <Text style={{ color: '#FFFFFF', fontSize: 16 }}>
              Fechar foto
            </Text>
          </Pressable>
        </View>
      </Modal>
    </View>
  );
}
