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
import { meetingsApi } from '../../api/endpoints';
import type { Meeting, AcademicYear } from '../../types';

const meetingSchema = z.object({
  dateReunion: z.string().min(1, 'Date de reunion est obligatoire'),
  lieu: z.string().optional(),
  anneeUniversitaireId: z.number().min(1, 'Annee universitaire est obligatoire'),
});

type MeetingFormData = z.infer<typeof meetingSchema>;

interface MeetingFormProps {
  open: boolean;
  meeting: Meeting | null;
  academicYears: AcademicYear[];
  onClose: () => void;
}

export default function MeetingForm({ open, meeting, academicYears, onClose }: MeetingFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!meeting;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<MeetingFormData>({
    resolver: zodResolver(meetingSchema),
  });

  useEffect(() => {
    if (open) {
      if (meeting) {
        reset({
          dateReunion: meeting.dateReunion?.split('T')[0] || '',
          lieu: meeting.lieu || '',
          anneeUniversitaireId: meeting.anneeUniversitaireId,
        });
      } else {
        reset({
          dateReunion: '',
          lieu: '',
          anneeUniversitaireId: 0,
        });
      }
    }
  }, [open, meeting, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { dateReunion: string; lieu?: string; anneeUniversitaireId: number }) =>
      meetingsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['meetings'] });
      enqueueSnackbar('Meeting created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create meeting', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: Partial<Meeting> }) =>
      meetingsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['meetings'] });
      enqueueSnackbar('Meeting updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update meeting', { variant: 'error' });
    },
  });

  const onSubmit = (data: MeetingFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: meeting.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Meeting' : 'Create Meeting'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <TextField
                {...register('dateReunion')}
                label="Date Reunion"
                type="date"
                fullWidth
                InputLabelProps={{ shrink: true }}
                error={!!errors.dateReunion}
                helperText={errors.dateReunion?.message}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                {...register('lieu')}
                label="Lieu"
                fullWidth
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
