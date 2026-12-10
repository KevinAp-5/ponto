
import { useMemo, useState } from 'react';
import {
  View,
  Text,
  TextInput,
  FlatList,
  Pressable,
} from 'react-native';

import {
  Search,
  UserRound,
  ChevronRight,
  Clock3,
  ArrowLeft,
} from 'lucide-react-native';

import { NativeStackScreenProps } from '@react-navigation/native-stack';

import { RootStackParamList } from '../../types/navigation.types';
import { employeesMock } from '../../data/employees.mock';
import { colors } from '../../theme/colors';

import { styles } from './styles';

type Props = NativeStackScreenProps<
  RootStackParamList,
  'EmployeeSelection'
>;

export default function EmployeeSelection({ navigation }: Props) {
  const [search, setSearch] = useState('');

  const employees = useMemo(() => {
    return employeesMock.filter(employee =>
      employee.name.toLowerCase().includes(search.toLowerCase())
    );
  }, [search]);

  function handleSelectEmployee(employeeId: string) {
    navigation.navigate('PunchConfirmation', { employeeId });
  }

  function handleEmployeeHistory(employeeId: string) {
    navigation.navigate('EmployeeHistory', { employeeId });
  }

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Pressable
          onPress={() => navigation.goBack()}
          style={styles.backButton}
        >
          <ArrowLeft size={22} color={colors.primary} />
        </Pressable>

        <View>
          <Text style={styles.headerTitle}>Colaboradores</Text>
          <Text style={styles.headerSubtitle}>
            Terminal GLAD Service
          </Text>
        </View>
      </View>

      <View style={styles.introduction}>
        <Text style={styles.title}>
          Quem está registrando?
        </Text>

        <Text style={styles.description}>
          Selecione seu nome para continuar com o registro de ponto.
        </Text>
      </View>

      <View style={styles.searchContainer}>
        <Search size={20} color={colors.textSecondary} />

        <TextInput
          style={styles.searchInput}
          placeholder="Pesquisar colaborador..."
          placeholderTextColor={colors.textLight}
          value={search}
          onChangeText={setSearch}
          autoCapitalize="none"
        />
      </View>

      <View style={styles.listHeader}>
        <Text style={styles.listTitle}>
          Funcionários do posto
        </Text>

        <Text style={styles.employeeCount}>
          {employees.filter(employee => employee.active).length} ativos
        </Text>
      </View>

      <FlatList
        data={employees}
        keyExtractor={item => item.id}
        showsVerticalScrollIndicator={false}
        contentContainerStyle={styles.listContent}
        ListEmptyComponent={
          <View style={styles.emptyContainer}>
            <UserRound size={32} color={colors.textLight} />

            <Text style={styles.emptyTitle}>
              Nenhum colaborador encontrado
            </Text>

            <Text style={styles.emptyDescription}>
              Tente pesquisar por outro nome.
            </Text>
          </View>
        }
        renderItem={({ item }) => (
          <View style={styles.employeeCard}>
            <Pressable
              style={styles.employeeInfo}
              disabled={!item.active}
              onPress={() => handleSelectEmployee(item.id)}
            >
              <View style={styles.avatar}>
                <UserRound size={22} color={colors.primary} />
              </View>

              <View style={styles.employeeDetails}>
                <Text style={styles.employeeName}>
                  {item.name}
                </Text>

                <Text style={styles.employeePosition}>
                  {item.position}
                </Text>

                <View style={styles.statusContainer}>
                  <View
                    style={[
                      styles.statusDot,
                      {
                        backgroundColor: item.active
                          ? colors.success
                          : colors.textLight,
                      },
                    ]}
                  />

                  <Text
                    style={[
                      styles.statusText,
                      {
                        color: item.active
                          ? colors.success
                          : colors.textLight,
                      },
                    ]}
                  >
                    {item.active ? 'Ativo' : 'Inativo'}
                  </Text>
                </View>
              </View>

              {item.active && (
                <ChevronRight size={20} color={colors.textLight} />
              )}
            </Pressable>

            <Pressable
              style={styles.historyButton}
              onPress={() => handleEmployeeHistory(item.id)}
            >
              <Clock3 size={17} color={colors.primary} />
              <Text style={styles.historyButtonText}>
                Histórico
              </Text>
            </Pressable>
          </View>
        )}
      />

      <Text style={styles.footer}>
        GLAD Service · Controle de frequência
      </Text>
    </View>
  );
}
