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
import { programsApi } from '../../api/endpoints';
import type { Program, Department } from '../../types';

const programSchema = z.object({
  titre: z.string().min(1, 'Titre est obligatoire'),
  departementId: z.number().min(1, 'Departement est obligatoire'),
});

type ProgramFormData = z.infer<typeof programSchema>;

interface ProgramFormProps {
  open: boolean;
  program: Program | null;
  departments: Department[];
  onClose: () => void;
}

export default function ProgramForm({ open, program, departments, onClose }: ProgramFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!program;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ProgramFormData>({
    resolver: zodResolver(programSchema),
  });

  useEffect(() => {
    if (open) {
      if (program) {
        reset({
          titre: program.titre,
          departementId: program.departementId,
        });
      } else {
        reset({
          titre: '',
          departementId: 0,
        });
      }
    }
  }, [open, program, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { titre: string; departementId: number }) => programsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['programs'] });
      enqueueSnackbar('Program created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create program', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { titre: string; departementId: number } }) =>
      programsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['programs'] });
      enqueueSnackbar('Program updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update program', { variant: 'error' });
    },
  });

  const onSubmit = (data: ProgramFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: program.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Program' : 'Create Program'}</DialogTitle>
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
              <FormControl fullWidth error={!!errors.departementId}>
                <InputLabel>Departement</InputLabel>
                <Select
                  {...register('departementId', { valueAsNumber: true })}
                  label="Departement"
                >
                  {departments.map((dept) => (
                    <MenuItem key={dept.id} value={dept.id}>
                      {dept.nom}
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
