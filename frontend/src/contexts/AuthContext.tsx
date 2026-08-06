import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSnackbar } from 'notistack';
import type { User, LoginRequest, RegisterRequest } from '../types';
import { authApi } from '../api/endpoints';
import apiClient from '../api/client';
import { tokenStore } from '../api/tokenStore';

interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
  changePassword: (oldPassword: string, newPassword: string) => Promise<void>;
  updateUser: (user: User) => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const navigate = useNavigate();
  const { enqueueSnackbar } = useSnackbar();

  useEffect(() => {
    const initAuth = async () => {
      // The access token lives in memory only (see tokenStore), so after a
      // full page reload it is gone. Attempt a silent refresh via the HttpOnly
      // SameSite=Strict cookie; if no session exists this 401s and clears state.
      try {
        const token = tokenStore.getAccessToken();
        if (!token) {
          const refreshed = await authApi.refreshToken();
          tokenStore.setAccessToken(refreshed.accessToken);
          apiClient.defaults.headers.common.Authorization = `Bearer ${refreshed.accessToken}`;
        } else {
          apiClient.defaults.headers.common.Authorization = `Bearer ${token}`;
        }
        const response = await apiClient.get<User>('/auth/me');
        setUser(response.data);
      } catch {
        tokenStore.clear();
        delete apiClient.defaults.headers.common.Authorization;
      }
      setIsLoading(false);
    };

    initAuth();
  }, []);

  const login = useCallback(
    async (data: LoginRequest) => {
      try {
        const response = await authApi.login(data);
        tokenStore.setAccessToken(response.accessToken);
        apiClient.defaults.headers.common.Authorization = `Bearer ${response.accessToken}`;

        if (response.passwordChangeRequired) {
          enqueueSnackbar('Veuillez definir un nouveau mot de passe avant de continuer.', { variant: 'warning' });
          navigate('/change-password');
          return;
        }

        const userResponse = await apiClient.get<User>('/auth/me');
        setUser(userResponse.data);
        enqueueSnackbar('Connexion reussie', { variant: 'success' });
        navigate('/');
      } catch (error: unknown) {
        const message = (error as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Echec de la connexion';
        enqueueSnackbar(message, { variant: 'error' });
        throw error;
      }
    },
    [navigate, enqueueSnackbar]
  );

  const register = useCallback(
    async (data: RegisterRequest) => {
      try {
        await authApi.register(data);
        enqueueSnackbar('Inscription reussie. Connectez-vous.', { variant: 'success' });
        navigate('/login');
      } catch (error: unknown) {
        const message = (error as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Echec de l\'inscription';
        enqueueSnackbar(message, { variant: 'error' });
        throw error;
      }
    },
    [navigate, enqueueSnackbar]
  );

  const logout = useCallback(async () => {
    // Best-effort server-side revocation + cookie clearing. If the call fails
    // (e.g. network) we still clear local state so the user is signed out.
    try {
      await apiClient.post('/auth/logout', {}, { withCredentials: true });
    } catch {
      // ignore - local cleanup below is authoritative for the client session
    }
    tokenStore.clear();
    delete apiClient.defaults.headers.common.Authorization;
    setUser(null);
    navigate('/login');
    enqueueSnackbar('Deconnexion reussie', { variant: 'info' });
  }, [navigate, enqueueSnackbar]);

  const updateUser = useCallback((updatedUser: User) => {
    setUser(updatedUser);
  }, []);

  const changePassword = useCallback(
    async (oldPassword: string, newPassword: string) => {
      await authApi.changePassword({ oldPassword, newPassword });
      enqueueSnackbar('Mot de passe modifie avec succes', { variant: 'success' });
      navigate('/');
    },
    [navigate, enqueueSnackbar]
  );

  return (
    <AuthContext.Provider
      value={{
        user,
        isLoading,
        isAuthenticated: !!user,
        login,
        register,
        logout,
        changePassword,
        updateUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
