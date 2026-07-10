import { useState } from 'react';
import {
  Box,
  TextField,
  InputAdornment,
  IconButton,
  Tooltip,
  Chip,
} from '@mui/material';
import { DataGrid, type GridColDef, type GridPaginationModel } from '@mui/x-data-grid';
import {
  Search as SearchIcon,
  Clear as ClearIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Visibility as ViewIcon,
} from '@mui/icons-material';
import { useI18n } from '../../i18n/I18nContext';

interface ActionButton {
  icon: React.ReactNode;
  tooltip: string;
  onClick: (id: string | number) => void;
  color?: 'primary' | 'secondary' | 'error' | 'warning' | 'info';
}

interface DataTableProps {
  rows: Record<string, unknown>[];
  columns: GridColDef[];
  isLoading?: boolean;
  totalRows?: number;
  page?: number;
  pageSize?: number;
  searchPlaceholder?: string;
  onSearch?: (search: string) => void;
  onPageChange?: (page: number) => void;
  onPageSizeChange?: (pageSize: number) => void;
  actions?: ActionButton[];
  onEdit?: (id: string | number) => void;
  onDelete?: (id: string | number) => void;
  onView?: (id: string | number) => void;
  enableSearch?: boolean;
  searchValue?: string;
}

export default function DataTable({
  rows,
  columns,
  isLoading = false,
  totalRows = 0,
  page = 0,
  pageSize = 10,
  searchPlaceholder: searchPlaceholderProp,
  onSearch,
  onPageChange,
  onPageSizeChange,
  actions,
  onEdit,
  onDelete,
  onView,
  enableSearch = true,
  searchValue: externalSearchValue,
}: DataTableProps) {
  const { t } = useI18n();
  const [internalSearch, setInternalSearch] = useState('');
  const searchPlaceholder = searchPlaceholderProp ?? (t.common.search || 'Search...');
  const searchValue = externalSearchValue !== undefined ? externalSearchValue : internalSearch;

  const allColumns: GridColDef[] = [
    ...columns,
    ...(onEdit || onDelete || onView || actions) ? [
      {
        field: 'actions',
        headerName: 'Actions',
        width: 150,
        sortable: false,
        filterable: false,
        renderCell: (params: { row: Record<string, unknown> }) => (
          <Box sx={{ display: 'flex', gap: 0.5 }}>
            {onView && (
              <Tooltip title="View">
                <IconButton size="small" color="info" onClick={() => onView(params.row.id as string | number)}>
                  <ViewIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
            {onEdit && (
              <Tooltip title={t.common.edit || 'Edit'}>
                <IconButton size="small" color="primary" onClick={() => onEdit(params.row.id as string | number)}>
                  <EditIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
            {onDelete && (
              <Tooltip title={t.common.delete || 'Delete'}>
                <IconButton size="small" color="error" onClick={() => onDelete(params.row.id as string | number)}>
                  <DeleteIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
            {actions?.map((action, index) => (
              <Tooltip key={index} title={action.tooltip}>
                <IconButton
                  size="small"
                  color={action.color || 'primary'}
                  onClick={() => action.onClick(params.row.id as string | number)}
                >
                  {action.icon}
                </IconButton>
              </Tooltip>
            ))}
          </Box>
        ),
      },
    ] : [],
  ];

  const handleSearchChange = (value: string) => {
    if (externalSearchValue === undefined) {
      setInternalSearch(value);
    }
    onSearch?.(value);
  };

  const handleSearchSubmit = () => {
    onSearch?.(searchValue);
  };

  return (
    <Box>
      {enableSearch && (
        <Box sx={{ mb: 2, display: 'flex', alignItems: 'center', gap: 1 }}>
          <TextField
            size="small"
            placeholder={searchPlaceholder}
            value={searchValue}
            onChange={(e) => handleSearchChange(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                handleSearchSubmit();
              }
            }}
            sx={{ minWidth: 300 }}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <SearchIcon color="action" />
                </InputAdornment>
              ),
              endAdornment: searchValue ? (
                <InputAdornment position="end">
                  <IconButton size="small" onClick={() => handleSearchChange('')}>
                    <ClearIcon fontSize="small" />
                  </IconButton>
                </InputAdornment>
              ) : null,
            }}
          />
          <Chip
            label={`${totalRows} records`}
            size="small"
            variant="outlined"
          />
        </Box>
      )}

      <Box sx={{ height: 500, width: '100%' }}>
        <DataGrid
          rows={rows}
          columns={allColumns}
          loading={isLoading}
          rowCount={totalRows}
          paginationMode="server"
          paginationModel={{ page, pageSize }}
          onPaginationModelChange={(model: GridPaginationModel) => {
            onPageChange?.(model.page);
            onPageSizeChange?.(model.pageSize);
          }}
          pageSizeOptions={[5, 10, 25, 50]}
          disableRowSelectionOnClick
          getRowId={(row) => row.id}
          sx={{
            border: 0,
            '& .MuiDataGrid-cell': {
              borderBottom: '1px solid',
              borderColor: 'divider',
            },
            '& .MuiDataGrid-columnHeaders': {
              borderBottom: '2px solid',
              borderColor: 'divider',
            },
          }}
        />
      </Box>
    </Box>
  );
}
