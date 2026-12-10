
export type RootStackParamList = {
  Home: undefined;
  EmployeeSelection: undefined;
  PunchConfirmation: {
    employeeId: string;
  };
  EmployeeHistory: {
    employeeId: string;
  };
  CameraCapture: {employeeId: string;}
};
