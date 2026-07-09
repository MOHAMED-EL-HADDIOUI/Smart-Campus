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
import { accreditationsApi } from '../../api/endpoints';
import type { Accreditation, Program } from '../../types';

const accreditationSchema = z.object({
  dateDebut: z.string().min(1, 'Date de debut est obligatoire'),
  dateFin: z.string().min(1, 'Date de fin est obligatoire'),
  filiereId: z.number().min(1, 'Filiere est obligatoire'),
});

type AccreditationFormData = z.infer<typeof accreditationSchema>;

interface AccreditationFormProps {
  open: boolean;
  accreditation: Accreditation | null;
  programs: Program[];
  onClose: () => void;
}

export default function AccreditationForm({ open, accreditation, programs, onClose }: AccreditationFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!accreditation;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AccreditationFormData>({
    resolver: zodResolver(accreditationSchema),
  });

  useEffect(() => {
    if (open) {
      if (accreditation) {
        reset({
          dateDebut: accreditation.dateDebut?.split('T')[0] || '',
          dateFin: accreditation.dateFin?.split('T')[0] || '',
          filiereId: accreditation.filiereId,
        });
      } else {
        reset({
          dateDebut: '',
          dateFin: '',
          filiereId: 0,
        });
      }
    }
  }, [open, accreditation, reset]);

  const createMutation = useMutation({
    mutationFn: (data: { dateDebut: string; dateFin: string; filiereId: number }) =>
      accreditationsApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['accreditations'] });
      enqueueSnackbar('Accreditation created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create accreditation', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { dateDebut: string; dateFin: string; filiereId: number } }) =>
      accreditationsApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['accreditations'] });
      enqueueSnackbar('Accreditation updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update accreditation', { variant: 'error' });
    },
  });

  const onSubmit = (data: AccreditationFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: accreditation.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const isLoading = createMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Accreditation' : 'Create Accreditation'}</DialogTitle>
      <form onSubmit={handleSubmit(onSubmit)}>
        <DialogContent>
          <Grid container spacing={2}>
            <Grid item xs={12}>
              <FormControl fullWidth error={!!errors.filiereId}>
                <InputLabel>Filiere</InputLabel>
                <Select
                  {...register('filiereId', { valueAsNumber: true })}
                  label="Filiere"
                >
                  {programs.map((prog) => (
                    <MenuItem key={prog.id} value={prog.id}>
                      {prog.titre}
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
