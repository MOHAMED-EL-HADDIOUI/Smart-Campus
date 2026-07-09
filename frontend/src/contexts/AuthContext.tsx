import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSnackbar } from 'notistack';
import type { User, LoginRequest, RegisterRequest } from '../types';
import { authApi } from '../api/endpoints';
import apiClient from '../api/client';

interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => void;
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
      const token = localStorage.getItem('accessToken');
      if (token) {
        try {
          apiClient.defaults.headers.common.Authorization = `Bearer ${token}`;
          const response = await apiClient.get<User>('/auth/me');
          setUser(response.data);
        } catch {
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
          delete apiClient.defaults.headers.common.Authorization;
        }
      }
      setIsLoading(false);
    };

    initAuth();
  }, []);

  const login = useCallback(
    async (data: LoginRequest) => {
      try {
        const response = await authApi.login(data);
        localStorage.setItem('accessToken', response.accessToken);
        localStorage.setItem('refreshToken', response.refreshToken);
        apiClient.defaults.headers.common.Authorization = `Bearer ${response.accessToken}`;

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

  const logout = useCallback(() => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    delete apiClient.defaults.headers.common.Authorization;
    setUser(null);
    navigate('/login');
    enqueueSnackbar('Deconnexion reussie', { variant: 'info' });
  }, [navigate, enqueueSnackbar]);

  const updateUser = useCallback((updatedUser: User) => {
    setUser(updatedUser);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        isLoading,
        isAuthenticated: !!user,
        login,
        register,
        logout,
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
