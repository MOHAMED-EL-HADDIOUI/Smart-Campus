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
import { elementsApi } from '../../api/endpoints';
import type { Element, Module } from '../../types';

const elementSchema = z.object({
  titre: z.string().min(1, 'Titre est obligatoire'),
  moduleId: z.number().min(1, 'Module est obligatoire'),
});

type ElementFormData = z.infer<typeof elementSchema>;

interface ElementFormProps {
  open: boolean;
  element: Element | null;
  modules: Module[];
  onClose: () => void;
}

export default function ElementForm({ open, element, modules, onClose }: ElementFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!element;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ElementFormData>({
    resolver: zodResolver(elementSchema),
  });

  useEffect(() => {
    if (open) {
      if (element) {
        reset({
          titre: element.titre,
          moduleId: element.moduleId,
        });
      } else {
        reset({
          titre: '',
          moduleId: 0,
        });
      }
    }
  }, [open, element, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { titre: string; moduleId: number }) => elementsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['elements'] });
      enqueueSnackbar('Element created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create element', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { titre: string; moduleId: number } }) =>
      elementsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['elements'] });
      enqueueSnackbar('Element updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update element', { variant: 'error' });
    },
  });

  const onSubmit = (data: ElementFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: element.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Element' : 'Create Element'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <TextField
                {...register('titre')}
                label="Titre"
                fullWidth
                error={!!errors.titre}
                helperText={errors.titre?.message}
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.moduleId}>
                <InputLabel>Module</InputLabel>
                <Select
                  {...register('moduleId', { valueAsNumber: true })}
                  label="Module"
                >
                  {modules.map((mod) => (
                    <MenuItem key={mod.id} value={mod.id}>
                      {mod.titre}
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
