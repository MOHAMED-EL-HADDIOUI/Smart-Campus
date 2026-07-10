import { useState } from 'react';
import { Box, Chip } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { activitiesApi, elementsApi } from '../../api/endpoints';
import type { Activity } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import ActivityForm from './ActivityForm';

const typeColors: Record<string, 'primary' | 'secondary' | 'info'> = {
  COURS: 'primary',
  TD: 'secondary',
  TP: 'info',
};

export default function ActivitiesPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editingActivity, setEditingActivity] = useState<Activity | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['activities', page, pageSize],
    queryFn: () => activitiesApi.getAll({ page, size: pageSize, sortBy: 'id', sortDir: 'asc' }),
  });

  const { data: elements } = useQuery({
    queryKey: ['elements-list'],
    queryFn: () => elementsApi.getAll({ size: 100 }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => activitiesApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['activities'] });
      enqueueSnackbar('Activity deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete activity', { variant: 'error' });
    },
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 80 },
    {
      field: 'type',
      headerName: 'Type',
      width: 120,
      renderCell: (params) => (
        <Chip label={params.value} size="small" color={typeColors[params.value as string] || 'default'} />
      ),
    },
    { field: 'volumeHoraire', headerName: 'Volume Horaire', width: 150, type: 'number' },
    { field: 'elementDeModuleId', headerName: 'Element ID', width: 150 },
  ];

  return (
    <Box>
      <PageHeader
        title="Activities"
        subtitle="Manage pedagogical activities"
        actionLabel="Add Activity"
        onAction={() => {
          setEditingActivity(null);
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
        searchPlaceholder="Search activities..."
        searchValue={search}
        onSearch={setSearch}
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const act = data?.content.find((a) => a.id === id);
          if (act) {
            setEditingActivity(act);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
      />

      <ActivityForm
        open={formOpen}
        activity={editingActivity}
        elements={elements?.content || []}
        onClose={() => {
          setFormOpen(false);
          setEditingActivity(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Activity"
        message="Are you sure you want to delete this activity? This action cannot be undone."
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
