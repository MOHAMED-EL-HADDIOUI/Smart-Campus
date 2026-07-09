import { describe, it, expect, vi } from 'vitest';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import DataTable from '../components/common/DataTable';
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

const mockColumns = [
  { field: 'name', headerName: 'Name', width: 200 },
  { field: 'email', headerName: 'Email', width: 250 },
];

const mockRows = [
  { id: 1, name: 'John Doe', email: 'john@example.com' },
  { id: 2, name: 'Jane Smith', email: 'jane@example.com' },
];

describe('DataTable', () => {
  it('renders column headers', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} />
    );
    expect(screen.getByText('Name')).toBeInTheDocument();
    expect(screen.getByText('Email')).toBeInTheDocument();
  });

  it('renders row data', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} />
    );
    expect(screen.getByText('John Doe')).toBeInTheDocument();
    expect(screen.getByText('jane@example.com')).toBeInTheDocument();
  });

  it('displays total record count', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} totalRows={25} />
    );
    expect(screen.getByText('25 records')).toBeInTheDocument();
  });

  it('shows search input when enableSearch is true (default)', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} />
    );
    expect(screen.getByPlaceholderText('Search...')).toBeInTheDocument();
  });

  it('hides search input when enableSearch is false', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} enableSearch={false} />
    );
    expect(screen.queryByPlaceholderText('Search...')).not.toBeInTheDocument();
  });

  it('calls onSearch when typing in search box', async () => {
    const onSearch = vi.fn();
    const user = userEvent.setup();
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} onSearch={onSearch} />
    );

    const searchInput = screen.getByPlaceholderText('Search...');
    await user.type(searchInput, 'test');

    expect(onSearch).toHaveBeenCalled();
  });

  it('shows edit button when onEdit is provided', () => {
    const onEdit = vi.fn();
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} onEdit={onEdit} />
    );
    const editButtons = screen.getAllByLabelText('Edit');
    expect(editButtons.length).toBeGreaterThan(0);
  });

  it('shows delete button when onDelete is provided', () => {
    const onDelete = vi.fn();
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} onDelete={onDelete} />
    );
    const deleteButtons = screen.getAllByLabelText('Delete');
    expect(deleteButtons.length).toBeGreaterThan(0);
  });

  it('calls onEdit with row id when edit button clicked', async () => {
    const onEdit = vi.fn();
    const user = userEvent.setup();
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} onEdit={onEdit} />
    );

    const editButtons = screen.getAllByLabelText('Edit');
    await user.click(editButtons[0]);

    expect(onEdit).toHaveBeenCalledWith(1);
  });

  it('uses custom search placeholder', () => {
    renderWithProviders(
      <DataTable rows={mockRows} columns={mockColumns} searchPlaceholder="Find departments..." />
    );
    expect(screen.getByPlaceholderText('Find departments...')).toBeInTheDocument();
  });

  it('shows empty rows when rows is empty', () => {
    renderWithProviders(
      <DataTable rows={[]} columns={mockColumns} totalRows={0} />
    );
    expect(screen.getByText('0 records')).toBeInTheDocument();
  });
});
