import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import PageHeader from '../components/common/PageHeader';
import { createTheme, ThemeProvider } from '@mui/material/styles';
import { MemoryRouter } from 'react-router-dom';

const theme = createTheme();

function renderWithProviders(ui: React.ReactElement) {
  return render(
    <MemoryRouter>
      <ThemeProvider theme={theme}>{ui}</ThemeProvider>
    </MemoryRouter>
  );
}

describe('PageHeader', () => {
  it('renders the title', () => {
    renderWithProviders(<PageHeader title="Departments" />);
    expect(screen.getByText('Departments')).toBeInTheDocument();
  });

  it('renders title as h1', () => {
    renderWithProviders(<PageHeader title="Teachers" />);
    const heading = screen.getByRole('heading', { level: 1 });
    expect(heading).toHaveTextContent('Teachers');
  });

  it('renders subtitle when provided', () => {
    renderWithProviders(
      <PageHeader title="Modules" subtitle="Manage academic modules" />
    );
    expect(screen.getByText('Manage academic modules')).toBeInTheDocument();
  });

  it('does not render subtitle when not provided', () => {
    renderWithProviders(<PageHeader title="Modules" />);
    expect(screen.queryByText(/manage/i)).not.toBeInTheDocument();
  });

  it('renders action button when actionLabel and onAction are provided', () => {
    const onAction = vi.fn();
    renderWithProviders(
      <PageHeader title="Page" actionLabel="Add New" onAction={onAction} />
    );
    expect(screen.getByRole('button', { name: /add new/i })).toBeInTheDocument();
  });

  it('calls onAction when action button is clicked', async () => {
    const onAction = vi.fn();
    const user = userEvent.setup();
    renderWithProviders(
      <PageHeader title="Page" actionLabel="Create" onAction={onAction} />
    );

    await user.click(screen.getByRole('button', { name: /create/i }));
    expect(onAction).toHaveBeenCalledTimes(1);
  });

  it('does not render button when only actionLabel is provided without onAction', () => {
    renderWithProviders(
      <PageHeader title="Page" actionLabel="Add New" />
    );
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });

  it('renders custom action node when action prop is provided', () => {
    renderWithProviders(
      <PageHeader title="Page" action={<button data-testid="custom-action">Custom</button>} />
    );
    expect(screen.getByTestId('custom-action')).toBeInTheDocument();
  });

  it('renders actionIcon inside the button', () => {
    const onAction = vi.fn();
    const AddIcon = () => <span data-testid="add-icon">+</span>;
    renderWithProviders(
      <PageHeader
        title="Page"
        actionLabel="Add"
        onAction={onAction}
        actionIcon={<AddIcon />}
      />
    );
    expect(screen.getByTestId('add-icon')).toBeInTheDocument();
  });
});
