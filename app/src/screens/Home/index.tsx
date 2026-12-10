
import { View, Text, Pressable } from 'react-native';
import { NativeStackScreenProps } from '@react-navigation/native-stack';

import { RootStackParamList } from '../../types/navigation.types';
import { styles } from './styles';

type Props = NativeStackScreenProps<RootStackParamList, 'Home'>;

export default function Home({ navigation }: Props) {
  return (
    <View style={styles.container}>
      <Text style={styles.brand}>GLAD SERVICE</Text>
      <Text style={styles.subtitle}>TERMINAL DE PONTO</Text>

      <View style={styles.welcome}>
        <Text style={styles.title}>Registro de ponto</Text>
        <Text style={styles.description}>
          Bem-vindo ao terminal GLAD.
        </Text>
      </View>

      <Pressable
        style={styles.button}
        onPress={() => navigation.navigate('EmployeeSelection')}
      >
        <Text style={styles.buttonText}>
          Iniciar registro
        </Text>
      </Pressable>

      <Text style={styles.footer}>
        GLAD Service · Controle de frequência
      </Text>
    </View>
  );
}
