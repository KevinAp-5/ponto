
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';

import { RootStackParamList } from '../types/navigation.types';
import { colors } from '../theme/colors';

import Home from '../screens/Home';

import EmployeeSelection from '../screens/EmployeeSelection';
import EmployeeHistory from '../screens/EmployeeHistory'



const Stack = createNativeStackNavigator<RootStackParamList>();

export default function Navigation() {
  return (
    <NavigationContainer>
      <Stack.Navigator
        initialRouteName="Home"
        screenOptions={{
          headerShown: false,
          contentStyle: {
            backgroundColor: colors.background,
          },
          animation: 'slide_from_right',
        }}
      >
        <Stack.Screen
          name="Home"
          component={Home}
        />

        <Stack.Screen
          name="EmployeeSelection"
          component={EmployeeSelection}
        />

        <Stack.Screen
          name="EmployeeHistory"
          component={EmployeeHistory}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
}
