import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { ThemeProvider } from '../contexts/ThemeContext';
import { I18nProvider } from '../i18n/I18nContext';
import NotFoundPage from '../pages/not-found/NotFoundPage';

function render404() {
  return render(
    <ThemeProvider>
      <I18nProvider>
        <MemoryRouter initialEntries={['/nonexistent']}>
          <Routes>
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </MemoryRouter>
      </I18nProvider>
    </ThemeProvider>
  );
}

describe('NotFoundPage', () => {
  it('shows 404 heading', () => {
    render404();
    expect(screen.getByText('404')).toBeInTheDocument();
  });

  it('shows translated not-found message (French default)', () => {
    render404();
    expect(screen.getByText(/page non trouvée/i)).toBeInTheDocument();
  });

  it('shows the descriptive error message', () => {
    render404();
    expect(screen.getByText(/n'existe pas/i)).toBeInTheDocument();
  });

  it('has a button linking back to dashboard', () => {
    render404();
    expect(screen.getByRole('button', { name: /tableau de bord/i })).toBeInTheDocument();
  });

  it('has a go-back button', () => {
    render404();
    const goBackButtons = screen.getAllByRole('button', { name: /retour/i });
    expect(goBackButtons.length).toBeGreaterThanOrEqual(1);
  });
});
