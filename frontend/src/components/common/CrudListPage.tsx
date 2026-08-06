import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import PageHeader from './PageHeader';
import DataTable from './DataTable';
import ConfirmDialog from './ConfirmDialog';
import type { CrudApi } from '../../api/crudFactory';
import type { ReactNode } from 'react';

interface CrudListPageProps<T> {
  api: CrudApi<T, unknown>;
  entityName: string;
  title: string;
  subtitle: string;
  addLabel: string;
  columns: GridColDef[];
  queryKey: string;
  searchPlaceholder?: string;
  renderForm: (props: {
    open: boolean;
    editingItem: T | null;
    onClose: () => void;
    onFormSuccess: () => void;
  }) => ReactNode;
}

export default function CrudListPage<T extends { id: number | string }>({
  api,
  entityName,
  title,
  subtitle,
  addLabel,
  columns,
  queryKey,
  searchPlaceholder,
  renderForm,
}: CrudListPageProps<T>) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<T | null>(null);
  const [deleteId, setDeleteId] = useState<number | string | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: [queryKey, page, pageSize, search],
    queryFn: () => api.getAll({ page, size: pageSize, sortBy: 'id', sortDir: 'asc', search: search || undefined }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number | string) => api.delete(id as number),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [queryKey] });
      enqueueSnackbar(`${entityName} supprim\u00e9 avec succ\u00e8s`, { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar(`\u00c9chec de la suppression`, { variant: 'error' });
    },
  });

  const handleFormSuccess = () => {
    queryClient.invalidateQueries({ queryKey: [queryKey] });
    setFormOpen(false);
    setEditingItem(null);
  };

  return (
    <Box>
      <PageHeader
        title={title}
        subtitle={subtitle}
        actionLabel={addLabel}
        onAction={() => {
          setEditingItem(null);
          setFormOpen(true);
        }}
      />

      <DataTable
        rows={(data?.content ?? []) as Record<string, unknown>[]}
        columns={columns}
        isLoading={isLoading}
        totalRows={data?.totalElements || 0}
        page={page}
        pageSize={pageSize}
        searchPlaceholder={searchPlaceholder ?? `Rechercher...`}
        searchValue={search}
        onSearch={setSearch}
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const item = data?.content.find((i) => i.id === id) as T | undefined;
          if (item) {
            setEditingItem(item);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id)}
      />

      {renderForm({
        open: formOpen,
        editingItem,
        onClose: () => {
          setFormOpen(false);
          setEditingItem(null);
        },
        onFormSuccess: handleFormSuccess,
      })}

      <ConfirmDialog
        open={deleteId !== null}
        title={`Supprimer ${entityName.toLowerCase()}`}
        message={`\u00cates-vous s\u00fbr de vouloir supprimer cet \u00e9l\u00e9ment ?`}
        loading={deleteMutation.isPending}
        onConfirm={() => {
          if (deleteId !== null) {
            deleteMutation.mutate(deleteId);
          }
        }}
        onCancel={() => setDeleteId(null)}
      />
    </Box>
  );
}
