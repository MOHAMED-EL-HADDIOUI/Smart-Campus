import {
  Box,
  Card,
  CardContent,
  Typography,
  Switch,
  Divider,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  Button,
} from '@mui/material';
import { useThemeMode } from '../../contexts/ThemeContext';
import { useAuth } from '../../contexts/AuthContext';
import PageHeader from '../../components/common/PageHeader';
import { useSnackbar } from 'notistack';

export default function SettingsPage() {
  const { mode, toggleTheme } = useThemeMode();
  const { user } = useAuth();
  const { enqueueSnackbar } = useSnackbar();

const handleClearCache = () => {
    // Tokens are kept in memory only (see tokenStore) - they are not stored in
    // localStorage, so clearing storage cannot invalidate the session. Clearing
    // only wipes non-auth cached data; the session continues until logout.
    Object.keys(localStorage)
      .filter((key) => !key.startsWith('sc_'))
      .forEach((key) => localStorage.removeItem(key));
    sessionStorage.clear();
    enqueueSnackbar('Cache cleared', { variant: 'success' });
  };

  return (
    <Box>
      <PageHeader title="Settings" subtitle="Manage your application settings" />

      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3, maxWidth: 600 }}>
        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Appearance
            </Typography>
            <Divider sx={{ mb: 2 }} />
            <List>
              <ListItem>
                <ListItemText
                  primary="Dark Mode"
                  secondary="Toggle between light and dark theme"
                />
                <ListItemSecondaryAction>
                  <Switch
                    edge="end"
                    checked={mode === 'dark'}
                    onChange={toggleTheme}
                  />
                </ListItemSecondaryAction>
              </ListItem>
            </List>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Account
            </Typography>
            <Divider sx={{ mb: 2 }} />
            <List>
              <ListItem>
                <ListItemText
                  primary="Name"
                  secondary={user ? `${user.firstName || ''} ${user.lastName || ''}`.trim() || user.username : 'N/A'}
                />
              </ListItem>
              <ListItem>
                <ListItemText
                  primary="Email"
                  secondary={user?.email || 'N/A'}
                />
              </ListItem>
              <ListItem>
                <ListItemText
                  primary="Role"
                  secondary={user?.role || 'N/A'}
                />
              </ListItem>
            </List>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Data Management
            </Typography>
            <Divider sx={{ mb: 2 }} />
            <Box sx={{ display: 'flex', gap: 2 }}>
              <Button variant="outlined" color="warning" onClick={handleClearCache}>
                Clear Local Cache
              </Button>
              <Button variant="outlined" color="info">
                Export Data
              </Button>
            </Box>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              About
            </Typography>
            <Divider sx={{ mb: 2 }} />
            <List>
              <ListItem>
                <ListItemText
                  primary="SmartCampus"
                  secondary="Version 1.0.0"
                />
              </ListItem>
              <ListItem>
                <ListItemText
                  primary="Build"
                  secondary={import.meta.env.VITE_BUILD_VERSION || 'Development'}
                />
              </ListItem>
            </List>
          </CardContent>
        </Card>
      </Box>
    </Box>
  );
}
