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
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useSnackbar } from 'notistack';
import { periodsApi } from '../../api/endpoints';
import type { Period, AcademicYear } from '../../types';

const periodSchema = z.object({
  libelle: z.string().min(1, 'Libelle est obligatoire'),
  dateDebut: z.string().min(1, 'Date de debut est obligatoire'),
  dateFin: z.string().min(1, 'Date de fin est obligatoire'),
  anneeUniversitaireId: z.number().min(1, 'Annee universitaire est obligatoire'),
});

type PeriodFormData = z.infer<typeof periodSchema>;

interface PeriodFormProps {
  open: boolean;
  period: Period | null;
  academicYears: AcademicYear[];
  onClose: () => void;
}

export default function PeriodForm({ open, period, academicYears, onClose }: PeriodFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!period;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<PeriodFormData>({
    resolver: zodResolver(periodSchema),
  });

  useEffect(() => {
    if (open) {
      if (period) {
        reset({
          libelle: period.libelle,
          dateDebut: period.dateDebut?.split('T')[0] || '',
          dateFin: period.dateFin?.split('T')[0] || '',
          anneeUniversitaireId: period.anneeUniversitaireId,
        });
      } else {
        reset({
          libelle: '',
          dateDebut: '',
          dateFin: '',
          anneeUniversitaireId: 0,
        });
      }
    }
  }, [open, period, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { libelle: string; dateDebut: string; dateFin: string; anneeUniversitaireId: number }) =>
      periodsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['periods'] });
      enqueueSnackbar('Period created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create period', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { libelle: string; dateDebut: string; dateFin: string; anneeUniversitaireId: number } }) =>
      periodsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['periods'] });
      enqueueSnackbar('Period updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update period', { variant: 'error' });
    },
  });

  const onSubmit = (data: PeriodFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: period.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Period' : 'Create Period'}</DialogTitle>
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
                placeholder="e.g., Semestre 1"
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.anneeUniversitaireId}>
                <InputLabel>Annee Universitaire</InputLabel>
                <Select
                  {...register('anneeUniversitaireId', { valueAsNumber: true })}
                  label="Annee Universitaire"
                >
                  {academicYears.map((year) => (
                    <MenuItem key={year.id} value={year.id}>
                      {year.libelle}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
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
