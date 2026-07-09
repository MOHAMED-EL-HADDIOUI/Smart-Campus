import { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Avatar,
  Grid,
  TextField,
  Button,
  Divider,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
} from '@mui/material';
import {
  Person as PersonIcon,
  Email as EmailIcon,
  Badge as BadgeIcon,
  CalendarToday as CalendarIcon,
  Edit as EditIcon,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import { useSnackbar } from 'notistack';
import apiClient from '../../api/client';
import PageHeader from '../../components/common/PageHeader';
import { format } from 'date-fns';

export default function ProfilePage() {
  const { user, updateUser } = useAuth();
  const { enqueueSnackbar } = useSnackbar();
  const [isEditing, setIsEditing] = useState(false);
  const [firstName, setFirstName] = useState(user?.firstName || '');
  const [lastName, setLastName] = useState(user?.lastName || '');

  const handleSave = async () => {
    try {
      await apiClient.put('/auth/me', { firstName, lastName });
      if (user) {
        updateUser({ ...user, firstName, lastName });
      }
      enqueueSnackbar('Profile updated successfully', { variant: 'success' });
      setIsEditing(false);
    } catch (error) {
      enqueueSnackbar('Failed to update profile', { variant: 'error' });
    }
  };

  return (
    <Box>
      <PageHeader
        title="Profile"
        subtitle="View and manage your profile"
        actionLabel={isEditing ? 'Cancel' : 'Edit Profile'}
        onAction={() => {
          setIsEditing(!isEditing);
          if (isEditing) {
            setFirstName(user?.firstName || '');
            setLastName(user?.lastName || '');
          }
        }}
        actionIcon={isEditing ? undefined : <EditIcon />}
      />

      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3, maxWidth: 600 }}>
        <Card>
          <CardContent sx={{ textAlign: 'center', py: 4 }}>
            <Avatar
              sx={{
                width: 100,
                height: 100,
                bgcolor: 'primary.main',
                fontSize: 40,
                mb: 2,
              }}
            >
              {user?.firstName?.charAt(0).toUpperCase() || user?.username?.charAt(0).toUpperCase()}
            </Avatar>
            {isEditing ? (
              <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center', maxWidth: 400, mx: 'auto' }}>
                <TextField
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  fullWidth
                  label="Prenom"
                />
                <TextField
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  fullWidth
                  label="Nom"
                />
              </Box>
            ) : (
              <Typography variant="h5" fontWeight="bold">
                {user ? `${user.firstName || ''} ${user.lastName || ''}`.trim() || user.username : ''}
              </Typography>
            )}
            <Typography variant="body1" color="text.secondary" sx={{ mt: 1 }}>
              {user?.role}
            </Typography>
            {isEditing && (
              <Button
                variant="contained"
                onClick={handleSave}
                sx={{ mt: 2 }}
              >
                Save Changes
              </Button>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Personal Information
            </Typography>
            <Divider sx={{ mb: 2 }} />
            <List>
              <ListItem>
                <ListItemIcon>
                  <PersonIcon color="primary" />
                </ListItemIcon>
                <ListItemText primary="Full Name" secondary={user ? `${user.firstName || ''} ${user.lastName || ''}`.trim() || 'N/A' : 'N/A'} />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <EmailIcon color="primary" />
                </ListItemIcon>
                <ListItemText primary="Email" secondary={user?.email || 'N/A'} />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <BadgeIcon color="primary" />
                </ListItemIcon>
                <ListItemText primary="Role" secondary={user?.role || 'N/A'} />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <CalendarIcon color="primary" />
                </ListItemIcon>
                <ListItemText
                  primary="Member Since"
                  secondary={
                    user?.createdAt
                      ? format(new Date(user.createdAt), 'MMMM d, yyyy')
                      : 'N/A'
                  }
                />
              </ListItem>
            </List>
          </CardContent>
        </Card>
      </Box>
    </Box>
  );
}
