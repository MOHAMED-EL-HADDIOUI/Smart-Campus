import { describe, it, expect, vi, beforeEach } from 'vitest';
import { renderHook, waitFor, act } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { SnackbarProvider } from 'notistack';
import { AuthProvider, useAuth } from '../contexts/AuthContext';
import type { User } from '../types';
import apiClient from '../api/client';
import { tokenStore } from '../api/tokenStore';

// Mock the api module
vi.mock('../api/client', () => ({
  default: {
    defaults: { headers: { common: {} } },
    get: vi.fn(),
    post: vi.fn(),
  },
}));

vi.mock('../api/endpoints', () => ({
  authApi: {
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
    refreshToken: vi.fn(),
    changePassword: vi.fn(),
  },
}));

function createWrapper() {
  return function Wrapper({ children }: { children: React.ReactNode }) {
    return (
      <MemoryRouter initialEntries={['/']}>
        <SnackbarProvider>
          <AuthProvider>{children}</AuthProvider>
        </SnackbarProvider>
      </MemoryRouter>
    );
  };
}

describe('AuthContext', () => {
  beforeEach(() => {
    tokenStore.clear();
    vi.clearAllMocks();
  });

  it('provides auth context via useAuth hook', () => {
    const wrapper = createWrapper();
    const { result } = renderHook(() => useAuth(), { wrapper });

    expect(result.current).toHaveProperty('user');
    expect(result.current).toHaveProperty('isLoading');
    expect(result.current).toHaveProperty('isAuthenticated');
    expect(result.current).toHaveProperty('login');
    expect(result.current).toHaveProperty('register');
    expect(result.current).toHaveProperty('logout');
    expect(result.current).toHaveProperty('updateUser');
  });

  it('starts with isLoading true and no user', async () => {
    const wrapper = createWrapper();
    const { result } = renderHook(() => useAuth(), { wrapper });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.user).toBeNull();
    expect(result.current.isAuthenticated).toBe(false);
  });

  it('loads user from in-memory token on init if token exists', async () => {
    tokenStore.setAccessToken('test-token');
    const mockUser = {
      id: 1,
      username: 'admin',
      email: 'admin@example.com',
      role: 'ADMIN',
      enabled: true,
      createdAt: '2024-01-01',
      updatedAt: '2024-01-01',
    };

    (apiClient.get as ReturnType<typeof vi.fn>).mockResolvedValueOnce({ data: mockUser });

    const wrapper = createWrapper();
    const { result } = renderHook(() => useAuth(), { wrapper });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.user).toEqual(mockUser);
    expect(result.current.isAuthenticated).toBe(true);
  });

  it('clears in-memory token and user if /auth/me fails on init', async () => {
    tokenStore.setAccessToken('invalid-token');
    (apiClient.get as ReturnType<typeof vi.fn>).mockRejectedValueOnce(new Error('Unauthorized'));

    const wrapper = createWrapper();
    const { result } = renderHook(() => useAuth(), { wrapper });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.user).toBeNull();
    expect(result.current.isAuthenticated).toBe(false);
    expect(tokenStore.getAccessToken()).toBeNull();
  });

  it('updateUser changes the user state', async () => {
    const wrapper = createWrapper();
    const { result } = renderHook(() => useAuth(), { wrapper });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    const updatedUser: User = {
      id: 1,
      username: 'admin',
      email: 'admin@example.com',
      role: 'ADMIN',
      enabled: true,
      createdAt: '2024-01-01',
      updatedAt: '2024-01-02',
    };

    act(() => {
      result.current.updateUser(updatedUser);
    });

    expect(result.current.user).toEqual(updatedUser);
    expect(result.current.isAuthenticated).toBe(true);
  });
});
