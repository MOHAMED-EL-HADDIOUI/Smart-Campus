import React from 'react';
import {
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  Avatar,
  LinearProgress,
  Chip,
  List,
  ListItem,
  ListItemAvatar,
  ListItemText,
  Divider,
  Alert,
} from '@mui/material';
import {
  People as PeopleIcon,
  Storage as StorageIcon,
  SmartToy as AIIcon,
  Api as ApiIcon,
  TrendingUp as TrendingUpIcon,
  Warning as WarningIcon,
} from '@mui/icons-material';

interface DashboardStats {
  activeUsers: number;
  storageUsed: number;
  storageLimit: number;
  aiTokensUsed: number;
  aiTokensLimit: number;
  apiCalls: number;
  apiLimit: number;
}

interface Activity {
  id: string;
  type: string;
  message: string;
  timestamp: string;
  user?: string;
}

interface PortalDashboardProps {
  organizationName: string;
  subscriptionStatus: string;
  stats: DashboardStats;
  recentActivity: Activity[];
  alerts: string[];
}

const PortalDashboard: React.FC<PortalDashboardProps> = ({
  organizationName,
  subscriptionStatus,
  stats,
  recentActivity,
  alerts,
}) => {
  const getSubscriptionColor = (status: string) => {
    switch (status) {
      case 'active': return 'success';
      case 'trialing': return 'info';
      case 'past_due': return 'warning';
      case 'canceled': return 'error';
      default: return 'default';
    }
  };

  const formatNumber = (num: number) => {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
  };

  return (
    <Box sx={{ p: 3 }}>
      {/* Header */}
      <Box sx={{ mb: 4, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h4" gutterBottom>
            Welcome to {organizationName}
          </Typography>
          <Chip
            label={subscriptionStatus}
            color={getSubscriptionColor(subscriptionStatus) as any}
            size="small"
          />
        </Box>
      </Box>

      {/* Alerts */}
      {alerts.length > 0 && (
        <Alert severity="warning" sx={{ mb: 3 }}>
          {alerts[0]}
        </Alert>
      )}

      {/* Stats Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ bgcolor: 'primary.main', mr: 2 }}>
                  <PeopleIcon />
                </Avatar>
                <Typography variant="h6">Active Users</Typography>
              </Box>
              <Typography variant="h4">{formatNumber(stats.activeUsers)}</Typography>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ bgcolor: 'success.main', mr: 2 }}>
                  <StorageIcon />
                </Avatar>
                <Typography variant="h6">Storage</Typography>
              </Box>
              <Typography variant="h4">
                {formatNumber(stats.storageUsed)} / {formatNumber(stats.storageLimit)}
              </Typography>
              <LinearProgress
                variant="determinate"
                value={(stats.storageUsed / stats.storageLimit) * 100}
                sx={{ mt: 1 }}
              />
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ bgcolor: 'info.main', mr: 2 }}>
                  <AIIcon />
                </Avatar>
                <Typography variant="h6">AI Tokens</Typography>
              </Box>
              <Typography variant="h4">
                {formatNumber(stats.aiTokensUsed)} / {formatNumber(stats.aiTokensLimit)}
              </Typography>
              <LinearProgress
                variant="determinate"
                value={(stats.aiTokensUsed / stats.aiTokensLimit) * 100}
                color="info"
                sx={{ mt: 1 }}
              />
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ bgcolor: 'warning.main', mr: 2 }}>
                  <ApiIcon />
                </Avatar>
                <Typography variant="h6">API Calls</Typography>
              </Box>
              <Typography variant="h4">
                {formatNumber(stats.apiCalls)} / {formatNumber(stats.apiLimit)}
              </Typography>
              <LinearProgress
                variant="determinate"
                value={(stats.apiCalls / stats.apiLimit) * 100}
                color="warning"
                sx={{ mt: 1 }}
              />
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Recent Activity */}
      <Grid container spacing={3}>
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Recent Activity
              </Typography>
              <List>
                {recentActivity.map((activity, index) => (
                  <React.Fragment key={activity.id}>
                    <ListItem>
                      <ListItemAvatar>
                        <Avatar sx={{ bgcolor: 'grey.300' }}>
                          <TrendingUpIcon />
                        </Avatar>
                      </ListItemAvatar>
                      <ListItemText
                        primary={activity.message}
                        secondary={activity.timestamp}
                      />
                    </ListItem>
                    {index < recentActivity.length - 1 && <Divider />}
                  </React.Fragment>
                ))}
              </List>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                System Status
              </Typography>
              <List>
                <ListItem>
                  <ListItemText
                    primary="Platform"
                    secondary="Operational"
                  />
                  <Chip label="OK" color="success" size="small" />
                </ListItem>
                <Divider />
                <ListItem>
                  <ListItemText
                    primary="AI Services"
                    secondary="Operational"
                  />
                  <Chip label="OK" color="success" size="small" />
                </ListItem>
                <Divider />
                <ListItem>
                  <ListItemText
                    primary="API"
                    secondary="Operational"
                  />
                  <Chip label="OK" color="success" size="small" />
                </ListItem>
              </List>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default PortalDashboard;
