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
  Grid,
} from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import { academicYearsApi } from '../../api/endpoints';
import type { AcademicYear } from '../../types';

const academicYearSchema = z.object({
  libelle: z.string().min(1, 'Libelle est obligatoire'),
  dateDebut: z.string().min(1, 'Date de debut est obligatoire'),
  dateFin: z.string().min(1, 'Date de fin est obligatoire'),
});

type AcademicYearFormData = z.infer<typeof academicYearSchema>;

interface AcademicYearFormProps {
  open: boolean;
  academicYear: AcademicYear | null;
  onClose: () => void;
}

export default function AcademicYearForm({ open, academicYear, onClose }: AcademicYearFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!academicYear;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AcademicYearFormData>({
    resolver: zodResolver(academicYearSchema),
  });

  useEffect(() => {
    if (open) {
      if (academicYear) {
        reset({
          libelle: academicYear.libelle,
          dateDebut: academicYear.dateDebut?.split('T')[0] || '',
          dateFin: academicYear.dateFin?.split('T')[0] || '',
        });
      } else {
        reset({
          libelle: '',
          dateDebut: '',
          dateFin: '',
        });
      }
    }
  }, [open, academicYear, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { libelle: string; dateDebut: string; dateFin: string }) =>
      academicYearsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      enqueueSnackbar('Academic year created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create academic year', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { libelle: string; dateDebut: string; dateFin: string } }) =>
      academicYearsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['academic-years'] });
      enqueueSnackbar('Academic year updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update academic year', { variant: 'error' });
    },
  });

  const onSubmit = (data: AcademicYearFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: academicYear.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Academic Year' : 'Create Academic Year'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <TextField
                {...register('libelle')}
                label="Libelle"
                fullWidth
                error={!!errors.libelle}
                helperText={errors.libelle?.message}
                placeholder="e.g., 2024-2025"
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                {...register('dateDebut')}
                label="Date Debut"
                type="date"
                fullWidth
                InputLabelProps={{ shrink: true }}
                error={!!errors.dateDebut}
                helperText={errors.dateDebut?.message}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                {...register('dateFin')}
                label="Date Fin"
                type="date"
                fullWidth
                InputLabelProps={{ shrink: true }}
                error={!!errors.dateFin}
                helperText={errors.dateFin?.message}
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={onClose} disabled={isLoading}>
            Cancel
          </Button>
          <Button type="submit" variant="contained" disabled={isLoading}>
            {isLoading ? 'Saving...' : isEditing ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
