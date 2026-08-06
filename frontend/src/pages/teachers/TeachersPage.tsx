import { useState } from 'react';
import { Box } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import type { GridColDef } from '@mui/x-data-grid';
import { teachersApi } from '../../api/endpoints';
import type { Enseignant } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import DataTable from '../../components/common/DataTable';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import TeacherForm from './TeacherForm';

export default function TeachersPage() {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [search, setSearch] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editingTeacher, setEditingTeacher] = useState<Enseignant | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['teachers', page, pageSize, search],
    queryFn: () => teachersApi.getAll({ page, size: pageSize, sortBy: 'id', sortDir: 'asc', search: search || undefined }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => teachersApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      enqueueSnackbar('Teacher deleted successfully', { variant: 'success' });
      setDeleteId(null);
    },
    onError: () => {
      enqueueSnackbar('Failed to delete teacher', { variant: 'error' });
    },
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 80 },
    { field: 'nom', headerName: 'Nom', flex: 1, minWidth: 150 },
    { field: 'prenom', headerName: 'Prenom', flex: 1, minWidth: 150 },
    { field: 'email', headerName: 'Email', flex: 1, minWidth: 200 },
    {
      field: 'type',
      headerName: 'Type',
      width: 120,
    },
  ];

  return (
    <Box>
      <PageHeader
        title="Teachers"
        subtitle="Manage teaching staff"
        actionLabel="Add Teacher"
        onAction={() => {
          setEditingTeacher(null);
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
        searchPlaceholder="Search teachers..."
        searchValue={search}
        onSearch={setSearch}
        onPageChange={setPage}
        onPageSizeChange={setPageSize}
        onEdit={(id) => {
          const t = data?.content.find((te) => te.id === id);
          if (t) {
            setEditingTeacher(t);
            setFormOpen(true);
          }
        }}
        onDelete={(id) => setDeleteId(id as number)}
      />

      <TeacherForm
        open={formOpen}
        teacher={editingTeacher}
        onClose={() => {
          setFormOpen(false);
          setEditingTeacher(null);
        }}
      />

      <ConfirmDialog
        open={deleteId !== null}
        title="Delete Teacher"
        message="Are you sure you want to delete this teacher? This action cannot be undone."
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
