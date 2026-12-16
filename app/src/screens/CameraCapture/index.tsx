
import { useEffect, useRef, useState } from 'react';
import {
  View,
  Text,
  Pressable,
  Image,
  ActivityIndicator,
  Alert,
} from 'react-native';

import {  
  CameraView,
  useCameraPermissions,
} from 'expo-camera';

import * as FileSystem from 'expo-file-system/legacy';

import { NativeStackScreenProps } from '@react-navigation/native-stack';
import { RootStackParamList } from '../../types/navigation.types';
import { employeesMock } from '../../data/employees.mock';
import {
  getEmployeePunches,
  registerPunch,
} from '../../services/punchService';

import {
  getNextPunch,
  punchLabels,
} from '../../utils/punchUtils';

import {
  getLocalDateKey,
} from '../../utils/dateUtils';
import { colors } from '../../theme/colors';
import { PunchType } from '../../types/punch.types';

type Props = NativeStackScreenProps<
  RootStackParamList,
  'CameraCapture'
>;

export default function CameraCapture({
  navigation,
  route,
}: Props) {
  const { employeeId } = route.params;

  const cameraRef = useRef<CameraView>(null);

  const [permission, requestPermission] = useCameraPermissions();
  const [cameraReady, setCameraReady] = useState(false);
  const [photoUri, setPhotoUri] = useState<string | null>(null);
  const [nextPunch, setNextPunch] = useState<PunchType | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const employee = employeesMock.find(
    item => item.id === employeeId,
  );

  useEffect(() => {
    async function loadNextPunch() {
      try {
        const punches = await getEmployeePunches(
          employeeId,
          getLocalDateKey(),
        );

        setNextPunch(getNextPunch(punches));
      } catch {
        Alert.alert(
          'Erro',
          'Não foi possível carregar a próxima marcação.',
        );
      } finally {
        setLoading(false);
      }
    }

    loadNextPunch();
  }, [employeeId]);

  async function takePhoto() {
    if (!cameraRef.current || !cameraReady || saving) {
      return;
    }

    try {
      const photo = await cameraRef.current.takePictureAsync({
        quality: 0.7,
      });

      if (photo?.uri) {
        setPhotoUri(photo.uri);
      }
    } catch {
      Alert.alert('Erro', 'Não foi possível capturar a foto.');
    }
  }

  async function confirmPunch() {
    if (!photoUri || !nextPunch || saving) {
      return;
    }

    try {
      setSaving(true);

      // if (!FileSystem.documentDirectory) {
      //   throw new Error('Diretório de armazenamento indisponível.');
      // }

      const directory = `${FileSystem.documentDirectory}punch-photos/`;

      const directoryInfo = await FileSystem.getInfoAsync(directory);

      if (!directoryInfo.exists) {
        await FileSystem.makeDirectoryAsync(directory, {
          intermediates: true,
        });
      }

      const permanentPhotoUri =
        `${directory}${employeeId}-${Date.now()}.jpg`;

      await FileSystem.copyAsync({
        from: photoUri,
        to: permanentPhotoUri,
      });

      const punch = await registerPunch(
        employeeId,
        permanentPhotoUri,
      );

      Alert.alert(
        'Marcação registrada!',
        `${punchLabels[punch.type]} registrada com sucesso.`,
        [
          {
            text: 'OK',
            onPress: () => {
              navigation.reset({
                index: 0,
                routes: [{ name: 'EmployeeSelection' }],
              });
            },
          },
        ],
      );
    } catch (error) {
      Alert.alert(
        'Erro ao registrar',
        error instanceof Error
          ? error.message
          : 'Não foi possível salvar a marcação.',
      );
    } finally {
      setSaving(false);
    }
  }

  if (!employee) {
    return (
      <View style={containerStyle}>
        <Text>Colaborador não encontrado.</Text>
      </View>
    );
  }

  if (loading || !permission) {
    return (
      <View style={containerStyle}>
        <ActivityIndicator size="large" color={colors.primary} />
        <Text>Preparando câmera...</Text>
      </View>
    );
  }

  if (!nextPunch) {
    return (
      <View style={containerStyle}>
        <Text style={titleStyle}>Marcações concluídas</Text>
        <Text>Você já realizou as quatro marcações de hoje.</Text>

        <Pressable
          onPress={() => navigation.popToTop()}
          style={buttonStyle}
        >
          <Text style={buttonTextStyle}>Voltar ao início</Text>
        </Pressable>
      </View>
    );
  }

  if (!permission.granted) {
    return (
      <View style={containerStyle}>
        <Text style={titleStyle}>Acesso à câmera</Text>

        <Text style={descriptionStyle}>
          Precisamos acessar a câmera frontal para registrar a foto
          como comprovante da sua marcação.
        </Text>

        <Pressable
          onPress={requestPermission}
          style={buttonStyle}
        >
          <Text style={buttonTextStyle}>Permitir câmera</Text>
        </Pressable>

        <Pressable
          onPress={() => navigation.goBack()}
          style={{ marginTop: 20 }}
        >
          <Text style={{ color: colors.textSecondary }}>
            Cancelar
          </Text>
        </Pressable>
      </View>
    );
  }

  return (
    <View style={containerStyle}>
      <Text style={titleStyle}>Registro de ponto</Text>

      <Text style={descriptionStyle}>
        {employee.name} · {punchLabels[nextPunch]}
      </Text>

      {photoUri ? (
        <Image
          source={{ uri: photoUri }}
          style={{
            width: '100%',
            height: 420,
            borderRadius: 14,
            marginTop: 20,
          }}
          resizeMode="cover"
        />
      ) : (
        <CameraView
          ref={cameraRef}
          style={{
            width: '100%',
            height: 420,
            marginTop: 20,
            borderRadius: 14,
            overflow: 'hidden',
          }}
          facing="front"
          onCameraReady={() => setCameraReady(true)}
        />
      )}

      {photoUri ? (
        <View style={{ width: '100%', gap: 12, marginTop: 20 }}>
          <Pressable
            onPress={confirmPunch}
            disabled={saving}
            style={buttonStyle}
          >
            {saving ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <Text style={buttonTextStyle}>
                Confirmar foto e registrar ponto
              </Text>
            )}
          </Pressable>

          <Pressable
            onPress={() => setPhotoUri(null)}
            disabled={saving}
            style={{ alignItems: 'center', padding: 12 }}
          >
            <Text style={{ color: colors.textSecondary }}>
              Tirar outra foto
            </Text>
          </Pressable>
        </View>
      ) : (
        <Pressable
          onPress={takePhoto}
          disabled={!cameraReady}
          style={[
            buttonStyle,
            { opacity: cameraReady ? 1 : 0.5 },
          ]}
        >
          <Text style={buttonTextStyle}>
            {cameraReady ? 'Tirar foto' : 'Iniciando câmera...'}
          </Text>
        </Pressable>
      )}

      <Pressable
        onPress={() => navigation.goBack()}
        disabled={saving}
        style={{ marginTop: 18, padding: 10 }}
      >
        <Text style={{ color: colors.textSecondary }}>
          Cancelar marcação
        </Text>
      </Pressable>
    </View>
  );
}

const containerStyle = {
  flex: 1,
  backgroundColor: colors.background,
  padding: 24,
  alignItems: 'center' as const,
  justifyContent: 'center' as const,
};

const titleStyle = {
  fontSize: 24,
  fontWeight: '700' as const,
  color: colors.primary,
  textAlign: 'center' as const,
};

const descriptionStyle = {
  fontSize: 15,
  color: colors.textSecondary,
  textAlign: 'center' as const,
  marginTop: 10,
};

const buttonStyle = {
  backgroundColor: colors.primary,
  padding: 16,
  borderRadius: 10,
  alignItems: 'center' as const,
  justifyContent: 'center' as const,
  width: '100%' as const,
  marginTop: 20,
  minHeight: 52,
};

const buttonTextStyle = {
  color: '#FFFFFF',
  fontSize: 16,
  fontWeight: '600' as const,
};
