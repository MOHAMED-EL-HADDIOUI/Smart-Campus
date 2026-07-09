import { useEffect, useState } from 'react';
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
import { teachersApi } from '../../api/endpoints';
import type { Enseignant } from '../../types';

const permanentSchema = z.object({
  nom: z.string().min(1, 'Nom est obligatoire'),
  prenom: z.string().min(1, 'Prenom est obligatoire'),
  email: z.string().email('Email invalide'),
  grade: z.enum(['PROFESSEUR', 'MAITRE_DE_CONFERENCES', 'CHARGE_DE_COURS']),
});

const vacataireSchema = z.object({
  nom: z.string().min(1, 'Nom est obligatoire'),
  prenom: z.string().min(1, 'Prenom est obligatoire'),
  email: z.string().email('Email invalide'),
  codeCIN: z.string().min(1, 'Code CIN est obligatoire'),
});

type PermanentFormData = z.infer<typeof permanentSchema>;
type VacataireFormData = z.infer<typeof vacataireSchema>;

interface TeacherFormProps {
  open: boolean;
  teacher: Enseignant | null;
  onClose: () => void;
}

export default function TeacherForm({ open, teacher, onClose }: TeacherFormProps) {
  const queryClient = useQueryClient();
  const { enqueueSnackbar } = useSnackbar();
  const isEditing = !!teacher;
  const [teacherType, setTeacherType] = useState<'PERMANENT' | 'VACATAIRE'>('PERMANENT');

  const {
    register: registerPermanent,
    handleSubmit: handleSubmitPermanent,
    reset: resetPermanent,
    formState: { errors: errorsPermanent },
  } = useForm<PermanentFormData>({
    resolver: zodResolver(permanentSchema),
  });

  const {
    register: registerVacataire,
    handleSubmit: handleSubmitVacataire,
    reset: resetVacataire,
    formState: { errors: errorsVacataire },
  } = useForm<VacataireFormData>({
    resolver: zodResolver(vacataireSchema),
  });

  useEffect(() => {
    if (open) {
      if (teacher) {
        setTeacherType(teacher.type);
        if (teacher.type === 'PERMANENT') {
          const p = teacher as Enseignant & { grade?: string };
          resetPermanent({
            nom: teacher.nom,
            prenom: teacher.prenom,
            email: teacher.email,
            grade: (p.grade as 'PROFESSEUR' | 'MAITRE_DE_CONFERENCES' | 'CHARGE_DE_COURS') || 'CHARGE_DE_COURS',
          });
        } else {
          const v = teacher as Enseignant & { codeCIN?: string };
          resetVacataire({
            nom: teacher.nom,
            prenom: teacher.prenom,
            email: teacher.email,
            codeCIN: v.codeCIN || '',
          });
        }
      } else {
        setTeacherType('PERMANENT');
        resetPermanent({ nom: '', prenom: '', email: '', grade: 'CHARGE_DE_COURS' });
        resetVacataire({ nom: '', prenom: '', email: '', codeCIN: '' });
      }
    }
  }, [open, teacher, resetPermanent, resetVacataire]);

  const createPermanentMutation = useMutation({
    mutationFn: (data: { nom: string; prenom: string; email: string; grade: string }) =>
      teachersApi.createPermanent(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      enqueueSnackbar('Teacher created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create teacher', { variant: 'error' });
    },
  });

  const createVacataireMutation = useMutation({
    mutationFn: (data: { nom: string; prenom: string; email: string; codeCIN: string }) =>
      teachersApi.createVacataire(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      enqueueSnackbar('Teacher created successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to create teacher', { variant: 'error' });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: Partial<Enseignant> }) =>
      teachersApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      enqueueSnackbar('Teacher updated successfully', { variant: 'success' });
      onClose();
    },
    onError: () => {
      enqueueSnackbar('Failed to update teacher', { variant: 'error' });
    },
  });

  const onSubmitPermanent = (data: PermanentFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: teacher.id, data });
    } else {
      createPermanentMutation.mutate(data);
    }
  };

  const onSubmitVacataire = (data: VacataireFormData) => {
    if (isEditing) {
      updateMutation.mutate({ id: teacher.id, data });
    } else {
      createVacataireMutation.mutate(data);
    }
  };

  const isLoading = createPermanentMutation.isPending || createVacataireMutation.isPending || updateMutation.isPending;

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{isEditing ? 'Edit Teacher' : 'Create Teacher'}</DialogTitle>
      {!isEditing && (
        <DialogContent>
          <FormControl fullWidth sx={{ mt: 1 }}>
            <InputLabel>Type</InputLabel>
            <Select
              value={teacherType}
              label="Type"
              onChange={(e) => setTeacherType(e.target.value as 'PERMANENT' | 'VACATAIRE')}
            >
              <MenuItem value="PERMANENT">Permanent</MenuItem>
              <MenuItem value="VACATAIRE">Vacataire</MenuItem>
            </Select>
          </FormControl>
        </DialogContent>
      )}
      {teacherType === 'PERMANENT' ? (
        <form onSubmit={handleSubmitPermanent(onSubmitPermanent)}>
          <DialogContent>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  {...registerPermanent('nom')}
                  label="Nom"
                  fullWidth
                  error={!!errorsPermanent.nom}
                  helperText={errorsPermanent.nom?.message}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  {...registerPermanent('prenom')}
                  label="Prenom"
                  fullWidth
                  error={!!errorsPermanent.prenom}
                  helperText={errorsPermanent.prenom?.message}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  {...registerPermanent('email')}
                  label="Email"
                  fullWidth
                  error={!!errorsPermanent.email}
                  helperText={errorsPermanent.email?.message}
                />
              </Grid>
              <Grid item xs={12}>
                <FormControl fullWidth error={!!errorsPermanent.grade}>
                  <InputLabel>Grade</InputLabel>
                  <Select {...registerPermanent('grade')} label="Grade">
                    <MenuItem value="PROFESSEUR">Professeur</MenuItem>
                    <MenuItem value="MAITRE_DE_CONFERENCES">Maitre de Conferences</MenuItem>
                    <MenuItem value="CHARGE_DE_COURS">Charge de Cours</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
            </Grid>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2 }}>
            <Button onClick={onClose} disabled={isLoading}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={isLoading}>
              {isLoading ? 'Saving...' : isEditing ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      ) : (
        <form onSubmit={handleSubmitVacataire(onSubmitVacataire)}>
          <DialogContent>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  {...registerVacataire('nom')}
                  label="Nom"
                  fullWidth
                  error={!!errorsVacataire.nom}
                  helperText={errorsVacataire.nom?.message}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  {...registerVacataire('prenom')}
                  label="Prenom"
                  fullWidth
                  error={!!errorsVacataire.prenom}
                  helperText={errorsVacataire.prenom?.message}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  {...registerVacataire('email')}
                  label="Email"
                  fullWidth
                  error={!!errorsVacataire.email}
                  helperText={errorsVacataire.email?.message}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  {...registerVacataire('codeCIN')}
                  label="Code CIN"
                  fullWidth
                  error={!!errorsVacataire.codeCIN}
                  helperText={errorsVacataire.codeCIN?.message}
                />
              </Grid>
            </Grid>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2 }}>
            <Button onClick={onClose} disabled={isLoading}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={isLoading}>
              {isLoading ? 'Saving...' : isEditing ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      )}
    </Dialog>
  );
}
