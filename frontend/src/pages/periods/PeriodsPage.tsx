import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { periodsApi, academicYearsApi } from '../../api/endpoints';
import type { Period } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import PeriodForm from './PeriodForm';
import { format } from 'date-fns';

export default function PeriodsPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [formOpen, setFormOpen] = useState(false);
  const [editingPeriod, setEditingPeriod] = useState<Period | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['periods', page, pageSize],
    queryFn: () => periodsApi.getAll({ page, size: pageSize }),
  });

  const { data: academicYears } = useQuery({
    queryKey: ['academic-years-list'],
    queryFn: () => academicYearsApi.getAll({ size: 100 }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => periodsApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['periods'] });
      enqueueSnackbar('Period deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete period', { variant: 'error' });
    },
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 80 },
    { field: 'libelle', headerName: 'Libelle', flex: 1, minWidth: 200 },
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
    { field: 'anneeUniversitaireId', headerName: 'Annee Universitaire ID', width: 200 },
  ];

  return (
    <Box>
      <PageHeader
        title="Periods"
        subtitle="Manage academic periods (semesters, trimesters)"
        actionLabel="Add Period"
        onAction={() => {
          setEditingPeriod(null);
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
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const period = data?.content.find((p) => p.id === id);
          if (period) {
            setEditingPeriod(period);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
        enableSearch={false}
      />

      <PeriodForm
        open={formOpen}
        period={editingPeriod}
        academicYears={academicYears?.content || []}
        onClose={() => {
          setFormOpen(false);
          setEditingPeriod(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Period"
        message="Are you sure you want to delete this period? This action cannot be undone."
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
