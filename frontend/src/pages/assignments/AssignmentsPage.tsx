import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { assignmentsApi, activitiesApi, teachersApi, academicYearsApi } from '../../api/endpoints';
import type { AffectationEnseignement } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import AssignmentForm from './AssignmentForm';
import { format } from 'date-fns';

export default function AssignmentsPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [formOpen, setFormOpen] = useState(false);
  const [editingAssignment, setEditingAssignment] = useState<AffectationEnseignement | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['assignments', page, pageSize],
    queryFn: () => assignmentsApi.getAll({ page, size: pageSize }),
  });

  const { data: activities } = useQuery({
    queryKey: ['activities-list'],
    queryFn: () => activitiesApi.getAll({ size: 100 }),
  });

  const { data: teachers } = useQuery({
    queryKey: ['teachers-list'],
    queryFn: () => teachersApi.getAll({ size: 100 }),
  });

  const { data: academicYears } = useQuery({
    queryKey: ['academic-years-list'],
    queryFn: () => academicYearsApi.getAll({ size: 100 }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => assignmentsApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['assignments'] });
      enqueueSnackbar('Assignment deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete assignment', { variant: 'error' });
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
    { field: 'activitePedagogiqueId', headerName: 'Activite ID', width: 150 },
    { field: 'enseignantId', headerName: 'Enseignant ID', width: 150 },
  ];

  return (
    <Box>
      <PageHeader
        title="Assignments"
        subtitle="Manage teacher-activity assignments"
        actionLabel="Add Assignment"
        onAction={() => {
          setEditingAssignment(null);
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
          const a = data?.content.find((as) => as.id === id);
          if (a) {
            setEditingAssignment(a);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
        enableSearch={false}
      />

      <AssignmentForm
        open={formOpen}
        assignment={editingAssignment}
        activities={activities?.content || []}
        teachers={teachers?.content || []}
        academicYears={academicYears?.content || []}
        onClose={() => {
          setFormOpen(false);
          setEditingAssignment(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Assignment"
        message="Are you sure you want to delete this assignment? This action cannot be undone."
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
