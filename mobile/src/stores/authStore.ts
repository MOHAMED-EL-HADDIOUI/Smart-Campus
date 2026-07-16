import { create } from 'zustand';
import * as SecureStore from 'expo-secure-store';
import * as LocalAuthentication from 'expo-local-authentication';
import apiClient from '../api/apiClient';

interface User {
  id: string;
  email: string;
  name: string;
  role: string;
  organizationId: string;
  avatarUrl?: string;
}

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  biometricEnabled: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  restoreSession: () => Promise<void>;
  enableBiometric: () => Promise<boolean>;
  authenticateWithBiometric: () => Promise<boolean>;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  isAuthenticated: false,
  isLoading: true,
  biometricEnabled: false,

  login: async (email: string, password: string) => {
    try {
      set({ isLoading: true });
      const result = await apiClient.login(email, password);
      set({
        user: result.user,
        isAuthenticated: true,
        isLoading: false,
      });
    } catch (error) {
      set({ isLoading: false });
      throw error;
    }
  },

  logout: async () => {
    await apiClient.logout();
    set({
      user: null,
      isAuthenticated: false,
    });
  },

  restoreSession: async () => {
    try {
      set({ isLoading: true });
      const isAuth = await apiClient.isAuthenticated();
      
      if (isAuth) {
        const user = await apiClient.getStoredUser();
        set({
          user,
          isAuthenticated: true,
          isLoading: false,
        });
      } else {
        set({ isLoading: false });
      }
    } catch (error) {
      set({ isLoading: false });
    }
  },

  enableBiometric: async () => {
    try {
      const compatible = await LocalAuthentication.hasHardwareAsync();
      const enrolled = await LocalAuthentication.isEnrolledAsync();
      
      if (compatible && enrolled) {
        await SecureStore.setItemAsync('biometricEnabled', 'true');
        set({ biometricEnabled: true });
        return true;
      }
      return false;
    } catch (error) {
      return false;
    }
  },

  authenticateWithBiometric: async () => {
    try {
      const biometricEnabled = await SecureStore.getItemAsync('biometricEnabled');
      if (biometricEnabled !== 'true') {
        return false;
      }

      const result = await LocalAuthentication.authenticateAsync({
        promptMessage: 'Authenticate to access SmartCampus',
        cancelLabel: 'Cancel',
        disableDeviceFallback: false,
      });

      return result.success;
    } catch (error) {
      return false;
    }
  },
}));
