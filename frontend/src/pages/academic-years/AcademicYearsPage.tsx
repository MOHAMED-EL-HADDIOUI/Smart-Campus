import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { academicYearsApi } from '../../api/endpoints';
import type { AcademicYear } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import AcademicYearForm from './AcademicYearForm';
import { format } from 'date-fns';

export default function AcademicYearsPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [formOpen, setFormOpen] = useState(false);
  const [editingYear, setEditingYear] = useState<AcademicYear | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['academic-years', page, pageSize],
    queryFn: () => academicYearsApi.getAll({ page, size: pageSize }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => academicYearsApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      enqueueSnackbar('Academic year deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete academic year', { variant: 'error' });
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
  ];

  return (
    <Box>
      <PageHeader
        title="Academic Years"
        subtitle="Manage academic years"
        actionLabel="Add Academic Year"
        onAction={() => {
          setEditingYear(null);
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
          const year = data?.content.find((y) => y.id === id);
          if (year) {
            setEditingYear(year);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
        enableSearch={false}
      />

      <AcademicYearForm
        open={formOpen}
        academicYear={editingYear}
        onClose={() => {
          setFormOpen(false);
          setEditingYear(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Academic Year"
        message="Are you sure you want to delete this academic year? This action cannot be undone."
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
