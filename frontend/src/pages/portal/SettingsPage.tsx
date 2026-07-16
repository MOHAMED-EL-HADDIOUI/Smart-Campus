import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Switch,
  FormControlLabel,
  Button,
  TextField,
  Divider,
  Alert,
  Snackbar,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
} from '@mui/material';
import { Save as SaveIcon, Security as SecurityIcon } from '@mui/icons-material';

interface Settings {
  mfaEnabled: boolean;
  emailNotifications: boolean;
  securityAlerts: boolean;
  billingNotifications: boolean;
  maintenanceNotifications: boolean;
  webhookUrl: string;
  webhookSecret: string;
}

interface SettingsPageProps {
  settings: Settings;
  onSave: (settings: Partial<Settings>) => Promise<void>;
  onEnableMfa: () => Promise<void>;
  onDisableMfa: () => Promise<void>;
}

const SettingsPage: React.FC<SettingsPageProps> = ({
  settings,
  onSave,
  onEnableMfa,
  onDisableMfa,
}) => {
  const [formData, setFormData] = useState<Partial<Settings>>(settings);
  const [loading, setLoading] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' as any });

  const handleChange = (field: keyof Settings, value: any) => {
    setFormData(prev => ({ ...prev, [field]: value }));
  };

  const handleSave = async () => {
    setLoading(true);
    try {
      await onSave(formData);
      setSnackbar({ open: true, message: 'Settings saved successfully', severity: 'success' });
    } catch (error) {
      setSnackbar({ open: true, message: 'Failed to save settings', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleMfaToggle = async () => {
    setLoading(true);
    try {
      if (formData.mfaEnabled) {
        await onDisableMfa();
        handleChange('mfaEnabled', false);
      } else {
        await onEnableMfa();
        handleChange('mfaEnabled', true);
      }
      setSnackbar({ open: true, message: 'MFA settings updated', severity: 'success' });
    } catch (error) {
      setSnackbar({ open: true, message: 'Failed to update MFA settings', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom>
        Settings
      </Typography>

      <Grid container spacing={3}>
        {/* Security Settings */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <SecurityIcon sx={{ mr: 1 }} />
                <Typography variant="h6">Security</Typography>
              </Box>
              
              <List>
                <ListItem>
                  <ListItemText
                    primary="Multi-Factor Authentication"
                    secondary="Add an extra layer of security to your account"
                  />
                  <ListItemSecondaryAction>
                    <Switch
                      edge="end"
                      checked={formData.mfaEnabled || false}
                      onChange={handleMfaToggle}
                      disabled={loading}
                    />
                  </ListItemSecondaryAction>
                </ListItem>
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* Notification Settings */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Notifications
              </Typography>
              
              <List>
                <ListItem>
                  <ListItemText primary="Email Notifications" />
                  <ListItemSecondaryAction>
                    <Switch
                      edge="end"
                      checked={formData.emailNotifications || false}
                      onChange={(e) => handleChange('emailNotifications', e.target.checked)}
                    />
                  </ListItemSecondaryAction>
                </ListItem>
                <ListItem>
                  <ListItemText primary="Security Alerts" />
                  <ListItemSecondaryAction>
                    <Switch
                      edge="end"
                      checked={formData.securityAlerts || false}
                      onChange={(e) => handleChange('securityAlerts', e.target.checked)}
                    />
                  </ListItemSecondaryAction>
                </ListItem>
                <ListItem>
                  <ListItemText primary="Billing Notifications" />
                  <ListItemSecondaryAction>
                    <Switch
                      edge="end"
                      checked={formData.billingNotifications || false}
                      onChange={(e) => handleChange('billingNotifications', e.target.checked)}
                    />
                  </ListItemSecondaryAction>
                </ListItem>
                <ListItem>
                  <ListItemText primary="Maintenance Notifications" />
                  <ListItemSecondaryAction>
                    <Switch
                      edge="end"
                      checked={formData.maintenanceNotifications || false}
                      onChange={(e) => handleChange('maintenanceNotifications', e.target.checked)}
                    />
                  </ListItemSecondaryAction>
                </ListItem>
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* Webhook Settings */}
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Webhooks
              </Typography>
              
              <TextField
                fullWidth
                label="Webhook URL"
                value={formData.webhookUrl || ''}
                onChange={(e) => handleChange('webhookUrl', e.target.value)}
                placeholder="https://your-app.com/webhooks"
                sx={{ mb: 2 }}
              />
              
              <TextField
                fullWidth
                label="Webhook Secret"
                value={formData.webhookSecret || ''}
                onChange={(e) => handleChange('webhookSecret', e.target.value)}
                type="password"
                helperText="Used to verify webhook signatures"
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
            {loading ? 'Saving...' : 'Save Settings'}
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

export default SettingsPage;
