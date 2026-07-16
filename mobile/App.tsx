import React, { useEffect } from 'react';
import { StatusBar } from 'expo-status-bar';
import { PaperProvider, DefaultTheme } from 'react-native-paper';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import AppNavigator from './src/navigation/AppNavigator';
import { useAuthStore } from './src/stores/authStore';
import notificationService from './src/services/notificationService';
import syncService from './src/services/syncService';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 2,
      staleTime: 5 * 60 * 1000, // 5 minutes
      cacheTime: 10 * 60 * 1000, // 10 minutes
    },
  },
});

const theme = {
  ...DefaultTheme,
  colors: {
    ...DefaultTheme.colors,
    primary: '#1976d2',
    secondary: '#dc004e',
    background: '#f5f5f5',
    surface: '#ffffff',
  },
};

export default function App() {
  const { restoreSession } = useAuthStore();

  useEffect(() => {
    // Restore session on app start
    restoreSession();

    // Setup notifications
    setupNotifications();

    // Setup sync listener
    const unsubscribe = syncService.addListener((status) => {
      console.log('Sync status:', status);
    });

    return () => {
      notificationService.removeListeners();
      unsubscribe();
    };
  }, []);

  const setupNotifications = async () => {
    const token = await notificationService.registerForPushNotifications();
    if (token) {
      await notificationService.sendTokenToServer();
    }

    notificationService.addNotificationListener((notification) => {
      console.log('Notification received:', notification);
    });

    notificationService.addResponseListener((response) => {
      console.log('Notification tapped:', response);
      // Handle deep linking based on notification data
    });
  };

  return (
    <QueryClientProvider client={queryClient}>
      <PaperProvider theme={theme}>
        <AppNavigator />
        <StatusBar style="auto" />
      </PaperProvider>
    </QueryClientProvider>
  );
}
