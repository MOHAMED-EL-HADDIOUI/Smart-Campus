import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { accreditationsApi, programsApi } from '../../api/endpoints';
import type { Accreditation } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import AccreditationForm from './AccreditationForm';
import { format } from 'date-fns';

export default function AccreditationsPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editingAccreditation, setEditingAccreditation] = useState<Accreditation | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['accreditations', page, pageSize],
    queryFn: () => accreditationsApi.getAll({ page, size: pageSize, sortBy: 'id', sortDir: 'asc' }),
  });

  const { data: programs } = useQuery({
    queryKey: ['programs-list'],
    queryFn: () => programsApi.getAll({ size: 100 }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => accreditationsApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['accreditations'] });
      enqueueSnackbar('Accreditation deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete accreditation', { variant: 'error' });
    },
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 80 },
    {
      field: 'dateDebut',
      headerName: 'Date Debut',
      width: 130,
      valueFormatter: (params) => params.value ? format(new Date(params.value), 'dd/MM/yyyy') : '',
    },
    {
      field: 'dateFin',
      headerName: 'Date Fin',
      width: 130,
      valueFormatter: (params) => params.value ? format(new Date(params.value), 'dd/MM/yyyy') : '',
    },
    { field: 'filiereId', headerName: 'Filiere ID', width: 120 },
  ];

  return (
    <Box>
      <PageHeader
        title="Accreditations"
        subtitle="Manage program accreditations"
        actionLabel="Add Accreditation"
        onAction={() => {
          setEditingAccreditation(null);
          setFormOpen(true);
        }}
      />

      <DataTable
        rows={(data?.content as unknown) as Record<string, unknown>[]}
        columns={columns}
        isLoading={isLoading}
        totalRows={data?.totalElements || 0}
        page={page}
        pageSize={pageSize}
        searchPlaceholder="Search accreditations..."
        searchValue={search}
        onSearch={setSearch}
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const acc = data?.content.find((a) => a.id === id);
          if (acc) {
            setEditingAccreditation(acc);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
      />

      <AccreditationForm
        open={formOpen}
        accreditation={editingAccreditation}
        programs={programs?.content || []}
        onClose={() => {
          setFormOpen(false);
          setEditingAccreditation(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Accreditation"
        message="Are you sure you want to delete this accreditation? This action cannot be undone."
        onConfirm={() => {
          if (deleteId !== null) {
            deleteMutation.mutate(deleteId);
          }
        }}
        onCancel={() => setDeleteId(null)}
        loading={deleteMutation.isPending}
      />
    </Box>
  );
}
