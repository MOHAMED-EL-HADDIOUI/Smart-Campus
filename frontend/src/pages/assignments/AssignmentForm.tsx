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
import { assignmentsApi } from '../../api/endpoints';
import type { AffectationEnseignement, Activity, Enseignant, AcademicYear } from '../../types';

const assignmentSchema = z.object({
  dateDebut: z.string().min(1, 'Date de debut est obligatoire'),
  dateFin: z.string().optional(),
  activitePedagogiqueId: z.number().min(1, 'Activite pedagogique est obligatoire'),
  enseignantId: z.number().min(1, 'Enseignant est obligatoire'),
  anneeUniversitaireId: z.number().min(1, 'Annee universitaire est obligatoire'),
});

type AssignmentFormData = z.infer<typeof assignmentSchema>;

interface AssignmentFormProps {
  open: boolean;
  assignment: AffectationEnseignement | null;
  activities: Activity[];
  teachers: Enseignant[];
  academicYears: AcademicYear[];
  onClose: () => void;
}

export default function AssignmentForm({
  open,
  assignment,
  activities,
  teachers,
  academicYears,
  onClose,
}: AssignmentFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!assignment;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AssignmentFormData>({
    resolver: zodResolver(assignmentSchema),
  });

  useEffect(() => {
    if (open) {
      if (assignment) {
        reset({
          dateDebut: assignment.dateDebut?.split('T')[0] || '',
          dateFin: assignment.dateFin?.split('T')[0] || '',
          activitePedagogiqueId: assignment.activitePedagogiqueId,
          enseignantId: assignment.enseignantId,
          anneeUniversitaireId: assignment.anneeUniversitaireId,
        });
      } else {
        reset({
          dateDebut: new Date().toISOString().split('T')[0],
          dateFin: '',
          activitePedagogiqueId: 0,
          enseignantId: 0,
          anneeUniversitaireId: 0,
        });
      }
    }
  }, [open, assignment, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { dateDebut: string; dateFin?: string; activitePedagogiqueId: number; enseignantId: number; anneeUniversitaireId: number }) =>
      assignmentsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['assignments'] });
      enqueueSnackbar('Assignment created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create assignment', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: Partial<AffectationEnseignement> }) =>
      assignmentsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['assignments'] });
      enqueueSnackbar('Assignment updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update assignment', { variant: 'error' });
    },
  });

  const onSubmit = (data: AssignmentFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: assignment.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Assignment' : 'Create Assignment'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.activitePedagogiqueId}>
                <InputLabel>Activite Pedagogique</InputLabel>
                <Select
                  {...register('activitePedagogiqueId', { valueAsNumber: true })}
                  label="Activite Pedagogique"
                >
                  {activities.map((act) => (
                    <MenuItem key={act.id} value={act.id}>
                      {act.type} - {act.volumeHoraire}h
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.enseignantId}>
                <InputLabel>Enseignant</InputLabel>
                <Select
                  {...register('enseignantId', { valueAsNumber: true })}
                  label="Enseignant"
                >
                  {teachers.map((t) => (
                    <MenuItem key={t.id} value={t.id}>
                      {t.prenom} {t.nom}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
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
