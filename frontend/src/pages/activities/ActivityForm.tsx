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
import { activitiesApi } from '../../api/endpoints';
import type { Activity, Element } from '../../types';

const activitySchema = z.object({
  type: z.enum(['COURS', 'TD', 'TP']),
  volumeHoraire: z.number().min(1, 'Volume horaire est obligatoire'),
  elementDeModuleId: z.number().min(1, 'Element de module est obligatoire'),
});

type ActivityFormData = z.infer<typeof activitySchema>;

interface ActivityFormProps {
  open: boolean;
  activity: Activity | null;
  elements: Element[];
  onClose: () => void;
}

export default function ActivityForm({ open, activity, elements, onClose }: ActivityFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!activity;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ActivityFormData>({
    resolver: zodResolver(activitySchema),
  });

  useEffect(() => {
    if (open) {
      if (activity) {
        reset({
          type: activity.type,
          volumeHoraire: activity.volumeHoraire,
          elementDeModuleId: activity.elementDeModuleId,
        });
      } else {
        reset({
          type: 'COURS',
          volumeHoraire: 1,
          elementDeModuleId: 0,
        });
      }
    }
  }, [open, activity, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { type: string; volumeHoraire: number; elementDeModuleId: number }) =>
      activitiesApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['activities'] });
      enqueueSnackbar('Activity created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create activity', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { type: string; volumeHoraire: number; elementDeModuleId: number } }) =>
      activitiesApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['activities'] });
      enqueueSnackbar('Activity updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update activity', { variant: 'error' });
    },
  });

  const onSubmit = (data: ActivityFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: activity.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Activity' : 'Create Activity'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.type}>
                <InputLabel>Type</InputLabel>
                <Select {...register('type')} label="Type">
                  <MenuItem value="COURS">Cours</MenuItem>
                  <MenuItem value="TD">TD</MenuItem>
                  <MenuItem value="TP">TP</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12}>
              <TextField
                {...register('volumeHoraire', { valueAsNumber: true })}
                label="Volume Horaire"
                type="number"
                fullWidth
                error={!!errors.volumeHoraire}
                helperText={errors.volumeHoraire?.message}
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.elementDeModuleId}>
                <InputLabel>Element de Module</InputLabel>
                <Select
                  {...register('elementDeModuleId', { valueAsNumber: true })}
                  label="Element de Module"
                >
                  {elements.map((elem) => (
                    <MenuItem key={elem.id} value={elem.id}>
                      {elem.titre}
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
