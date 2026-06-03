import type { ApiClient } from '@garden/api-client';
import type { DevicePlatform } from '@garden/types';
import * as Notifications from 'expo-notifications';
import { Platform } from 'react-native';

function platform(): DevicePlatform {
  if (Platform.OS === 'ios') return 'IOS';
  if (Platform.OS === 'android') return 'ANDROID';
  return 'WEB';
}

/**
 * Pede permissão, obtém o token de push e registra no backend.
 * O backend usa esse token para enviar lembretes via FCM/Expo.
 */
export async function registerForPush(api: ApiClient): Promise<void> {
  try {
    const { status: existing } = await Notifications.getPermissionsAsync();
    let status = existing;
    if (status !== 'granted') {
      status = (await Notifications.requestPermissionsAsync()).status;
    }
    if (status !== 'granted') {
      return;
    }
    const tokenResponse = await Notifications.getExpoPushTokenAsync();
    await api.notifications.registerDeviceToken({ token: tokenResponse.data, platform: platform() });
  } catch {
    // Push é opcional; falhas não devem quebrar o app.
  }
}
