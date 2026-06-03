// O Expo injeta variáveis EXPO_PUBLIC_* em process.env em tempo de build (Babel).
// Declaração mínima para tipar o acesso sem trazer @types/node para o React Native.
declare const process: {
  env: {
    [key: string]: string | undefined;
    EXPO_PUBLIC_API_URL?: string;
  };
};
