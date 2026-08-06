import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { SnackbarProvider } from 'notistack';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ThemeProvider } from '../contexts/ThemeContext';
import { I18nProvider } from '../i18n/I18nContext';
import { AuthProvider } from '../contexts/AuthContext';
import LoginPage from '../pages/login/LoginPage';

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
  },
}));

function renderWithProviders(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={['/login']}>
        <ThemeProvider>
          <I18nProvider>
            <SnackbarProvider>
              <AuthProvider>
                {ui}
              </AuthProvider>
            </SnackbarProvider>
          </I18nProvider>
        </ThemeProvider>
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
  });

  it('renders the login form with username and password fields', () => {
    renderWithProviders(<LoginPage />);

    expect(screen.getByLabelText(/nom d'utilisateur/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/mot de passe/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /connexion/i })).toBeInTheDocument();
  });

  it('displays SmartCampus branding', () => {
    renderWithProviders(<LoginPage />);

    expect(screen.getByText('SmartCampus')).toBeInTheDocument();
    expect(screen.getByText(/système de gestion académique/i)).toBeInTheDocument();
  });

  it('shows validation errors for empty fields', async () => {
    renderWithProviders(<LoginPage />);
    const user = userEvent.setup();

    await user.click(screen.getByRole('button', { name: /connexion/i }));

    await waitFor(() => {
      expect(screen.getByText(/at least 3 characters/i)).toBeInTheDocument();
      expect(screen.getByText(/at least 6 characters/i)).toBeInTheDocument();
    });
  });

  it('shows password visibility toggle', async () => {
    renderWithProviders(<LoginPage />);
    const user = userEvent.setup();

    const passwordInput = screen.getByLabelText(/mot de passe/i);
    expect(passwordInput).toHaveAttribute('type', 'password');

    const visibilityIcon = screen.getByTestId('VisibilityIcon');
    const toggleButton = visibilityIcon.closest('button')!;
    await user.click(toggleButton);

    expect(passwordInput).toHaveAttribute('type', 'text');
  });

  it('has a link to registration page', () => {
    renderWithProviders(<LoginPage />);

    expect(screen.getByText(/vous n'avez pas de compte/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /inscrire/i })).toHaveAttribute('href', '/register');
  });

  it('renders the form with proper accessibility attributes', () => {
    renderWithProviders(<LoginPage />);

    const alert = screen.queryByRole('alert');
    expect(alert).not.toBeInTheDocument();

    const form = document.querySelector('form');
    expect(form).toHaveAttribute('aria-labelledby', 'login-form-title');
  });
});
