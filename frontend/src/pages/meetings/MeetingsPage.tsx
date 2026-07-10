import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { meetingsApi, academicYearsApi } from '../../api/endpoints';
import type { Meeting } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import MeetingForm from './MeetingForm';
import { format } from 'date-fns';

export default function MeetingsPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editingMeeting, setEditingMeeting] = useState<Meeting | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['meetings', page, pageSize],
    queryFn: () => meetingsApi.getAll({ page, size: pageSize }),
  });

  const { data: academicYears } = useQuery({
    queryKey: ['academic-years-list'],
    queryFn: () => academicYearsApi.getAll({ size: 100 }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => meetingsApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['meetings'] });
      enqueueSnackbar('Meeting deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete meeting', { variant: 'error' });
    },
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 80 },
    {
      field: 'dateReunion',
      headerName: 'Date Reunion',
      width: 130,
      valueFormatter: (params) => params.value ? format(new Date(params.value), 'dd/MM/yyyy') : '',
    },
    { field: 'lieu', headerName: 'Lieu', flex: 1, minWidth: 150 },
    { field: 'anneeUniversitaireId', headerName: 'Annee Universitaire ID', width: 200 },
  ];

  return (
    <Box>
      <PageHeader
        title="Meetings"
        subtitle="Manage annual meetings"
        actionLabel="Add Meeting"
        onAction={() => {
          setEditingMeeting(null);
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
        searchPlaceholder="Search meetings..."
        searchValue={search}
        onSearch={setSearch}
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const m = data?.content.find((me) => me.id === id);
          if (m) {
            setEditingMeeting(m);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
      />

      <MeetingForm
        open={formOpen}
        meeting={editingMeeting}
        academicYears={academicYears?.content || []}
        onClose={() => {
          setFormOpen(false);
          setEditingMeeting(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Meeting"
        message="Are you sure you want to delete this meeting? This action cannot be undone."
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
