import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
} from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import { departmentsApi } from '../../api/endpoints';
import type { Department } from '../../types';

const departmentSchema = z.object({
  nom: z.string().min(1, 'Le nom est obligatoire'),
});

type DepartmentFormData = z.infer<typeof departmentSchema>;

interface DepartmentFormProps {
  open: boolean;
  department: Department | null;
  onClose: () => void;
  onSuccess: () => void;
}

export default function DepartmentForm({ open, department, onClose, onSuccess }: DepartmentFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!department;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<DepartmentFormData>({
    resolver: zodResolver(departmentSchema),
  });

  useEffect(() => {
    if (open) {
      if (department) {
        reset({ nom: department.nom });
      } else {
        reset({ nom: '' });
      }
    }
  }, [open, department, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { nom: string }) => departmentsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['departments'] });
      enqueueSnackbar('Departement cree avec succes', { variant: 'success' });
      onSuccess();
    },
    onError: () => {
      enqueueSnackbar('Echec de la creation du departement', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { nom: string } }) =>
      departmentsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['departments'] });
      enqueueSnackbar('Departement mis a jour avec succes', { variant: 'success' });
      onSuccess();
    },
    onError: () => {
      enqueueSnackbar('Echec de la mise a jour du departement', { variant: 'error' });
    },
  });

  const onSubmit = (data: DepartmentFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: department.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Modifier le departement' : 'Creer un departement'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <TextField
            {...register('nom')}
            label="Nom du departement"
            fullWidth
            error={!!errors.nom}
            helperText={errors.nom?.message}
            autoFocus
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={onClose} disabled={isLoading}>
            Annuler
          </Button>
          <Button type="submit" variant="contained" disabled={isLoading}>
            {isLoading ? 'Enregistrement...' : isEditing ? 'Modifier' : 'Creer'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
