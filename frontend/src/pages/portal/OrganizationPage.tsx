import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Grid,
  Avatar,
  Divider,
  Switch,
  FormControlLabel,
  Alert,
  Snackbar,
} from '@mui/material';
import { Save as SaveIcon, CloudUpload as UploadIcon } from '@mui/icons-material';

interface OrganizationData {
  id: string;
  name: string;
  slug: string;
  domain: string;
  logoUrl: string;
  primaryColor: string;
  timezone: string;
  language: string;
}

interface OrganizationPageProps {
  organization: OrganizationData;
  onSave: (data: Partial<OrganizationData>) => Promise<void>;
  onLogoUpload: (file: File) => Promise<string>;
}

const OrganizationPage: React.FC<OrganizationPageProps> = ({
  organization,
  onSave,
  onLogoUpload,
}) => {
  const [formData, setFormData] = useState<Partial<OrganizationData>>(organization);
  const [loading, setLoading] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' as any });

  const handleChange = (field: keyof OrganizationData, value: string) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const handleSave = async () => {
    setLoading(true);
    try {
      await onSave(formData);
      setSnackbar({ open: true, message: 'Organization updated successfully', severity: 'success' });
    } catch (error) {
      setSnackbar({ open: true, message: 'Failed to update organization', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleLogoUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (file) {
      try {
        const url = await onLogoUpload(file);
        setFormData(prev => ({ ...prev, logoUrl: url }));
        setSnackbar({ open: true, message: 'Logo uploaded successfully', severity: 'success' });
      } catch (error) {
        setSnackbar({ open: true, message: 'Failed to upload logo', severity: 'error' });
      }
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom>
        Organization Settings
      </Typography>

      <Grid container spacing={3}>
        {/* Basic Information */}
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Basic Information
              </Typography>
              
              <TextField
                fullWidth
                label="Organization Name"
                value={formData.name || ''}
                onChange={(e) => handleChange('name', e.target.value)}
                sx={{ mb: 2 }}
              />
              
              <TextField
                fullWidth
                label="Slug"
                value={formData.slug || ''}
                onChange={(e) => handleChange('slug', e.target.value)}
                disabled
                helperText="Slug cannot be changed"
                sx={{ mb: 2 }}
              />
              
              <TextField
                fullWidth
                label="Domain"
                value={formData.domain || ''}
                onChange={(e) => handleChange('domain', e.target.value)}
                placeholder="university.edu"
                sx={{ mb: 2 }}
              />
              
              <TextField
                fullWidth
                label="Timezone"
                value={formData.timezone || 'UTC'}
                onChange={(e) => handleChange('timezone', e.target.value)}
                select
                SelectProps={{ native: true }}
                sx={{ mb: 2 }}
              >
                <option value="UTC">UTC</option>
                <option value="America/New_York">Eastern Time</option>
                <option value="America/Chicago">Central Time</option>
                <option value="America/Denver">Mountain Time</option>
                <option value="America/Los_Angeles">Pacific Time</option>
                <option value="Europe/London">London</option>
                <option value="Europe/Paris">Paris</option>
              </TextField>
              
              <TextField
                fullWidth
                label="Language"
                value={formData.language || 'en'}
                onChange={(e) => handleChange('language', e.target.value)}
                select
                SelectProps={{ native: true }}
                sx={{ mb: 2 }}
              >
                <option value="en">English</option>
                <option value="fr">French</option>
                <option value="ar">Arabic</option>
                <option value="es">Spanish</option>
              </TextField>
            </CardContent>
          </Card>
        </Grid>

        {/* Branding */}
        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Branding
              </Typography>
              
              <Box sx={{ textAlign: 'center', mb: 3 }}>
                <Avatar
                  src={formData.logoUrl}
                  sx={{ width: 120, height: 120, mx: 'auto', mb: 2 }}
                />
                <Button
                  variant="outlined"
                  component="label"
                  startIcon={<UploadIcon />}
                >
                  Upload Logo
                  <input
                    type="file"
                    hidden
                    accept="image/*"
                    onChange={handleLogoUpload}
                  />
                </Button>
              </Box>
              
              <TextField
                fullWidth
                label="Primary Color"
                value={formData.primaryColor || '#1976d2'}
                onChange={(e) => handleChange('primaryColor', e.target.value)}
                type="color"
                sx={{ mb: 2 }}
              />
            </CardContent>
          </Card>
        </Grid>

        {/* Save Button */}
        <Grid item xs={12}>
          <Button
            variant="contained"
            startIcon={<SaveIcon />}
            onClick={handleSave}
            disabled={loading}
          >
            {loading ? 'Saving...' : 'Save Changes'}
          </Button>
        </Grid>
      </Grid>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(prev => ({ ...prev, open: false }))}
      >
        <Alert severity={snackbar.severity}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default OrganizationPage;
