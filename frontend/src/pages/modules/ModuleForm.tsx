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
import { modulesApi } from '../../api/endpoints';
import type { Module, Accreditation } from '../../types';

const moduleSchema = z.object({
  titre: z.string().min(1, 'Titre est obligatoire'),
  description: z.string().min(1, 'Description est obligatoire'),
  accreditationId: z.number().min(1, 'Accreditation est obligatoire'),
});

type ModuleFormData = z.infer<typeof moduleSchema>;

interface ModuleFormProps {
  open: boolean;
  module: Module | null;
  accreditations: Accreditation[];
  onClose: () => void;
}

export default function ModuleForm({ open, module, accreditations, onClose }: ModuleFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!module;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ModuleFormData>({
    resolver: zodResolver(moduleSchema),
  });

  useEffect(() => {
    if (open) {
      if (module) {
        reset({
          titre: module.titre,
          description: module.description,
          accreditationId: module.accreditationId,
        });
      } else {
        reset({
          titre: '',
          description: '',
          accreditationId: 0,
        });
      }
    }
  }, [open, module, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { titre: string; description: string; accreditationId: number }) =>
      modulesApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['modules'] });
      enqueueSnackbar('Module created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create module', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { titre: string; description: string; accreditationId: number } }) =>
      modulesApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['modules'] });
      enqueueSnackbar('Module updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update module', { variant: 'error' });
    },
  });

  const onSubmit = (data: ModuleFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: module.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Module' : 'Create Module'}</DialogTitle>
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
              <TextField
                {...register('description')}
                label="Description"
                fullWidth
                error={!!errors.description}
                helperText={errors.description?.message}
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.accreditationId}>
                <InputLabel>Accreditation</InputLabel>
                <Select
                  {...register('accreditationId', { valueAsNumber: true })}
                  label="Accreditation"
                >
                  {accreditations.map((acc) => (
                    <MenuItem key={acc.id} value={acc.id}>
                      {acc.dateDebut} - {acc.dateFin}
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
